package com.andina.sigeco.service;

import com.andina.sigeco.dto.PedidoRequest;
import com.andina.sigeco.exception.EstadoDesconocidoException;
import com.andina.sigeco.exception.ExistenciaInsuficienteException;
import com.andina.sigeco.exception.PedidoInvalidoException;
import com.andina.sigeco.exception.TransicionInvalidaException;
import com.andina.sigeco.model.Cliente;
import com.andina.sigeco.model.Pedido;
import com.andina.sigeco.model.PedidoDetalle;
import com.andina.sigeco.model.Producto;
import com.andina.sigeco.repository.ClienteRepository;
import com.andina.sigeco.repository.PedidoRepository;
import com.andina.sigeco.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class PedidoService {

    public static final double IVA = 0.16;
    public static final double DESCUENTO_MAYORISTA = 0.10;
    public static final double MONTO_MINIMO_DESCUENTO = 5000;

    private static final String CANCELADO = "CANCELADO";

    /** RN-05: estados a los que se puede pasar desde cada estado. ENTREGADO y CANCELADO son finales. */
    private static final Map<String, Set<String>> TRANSICIONES = Map.of(
            "NUEVO", Set.of("ENVIADO", CANCELADO),
            "ENVIADO", Set.of("ENTREGADO", CANCELADO),
            "ENTREGADO", Collections.emptySet(),
            CANCELADO, Collections.emptySet());

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final NotificacionService notificacionService;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ClienteRepository clienteRepository,
            ProductoRepository productoRepository,
            NotificacionService notificacionService) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.notificacionService = notificacionService;
    }

    public List<Pedido> listar() {
        return pedidoRepository.findAll(Sort.by(Sort.Direction.DESC, "fecha"));
    }

    public Pedido obtener(Long id) {
        return pedidoRepository.findById(id).get();
    }

    @Transactional
    public Pedido crear(PedidoRequest request) {
        validarRequest(request);
        Cliente cliente = clienteRepository.findById(request.getClienteId()).get();

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setFecha(new Date());
        pedido.setEstado("NUEVO");
        pedido.setFolio(generarFolio());

        // RN-04: se revisan todas las partidas antes de descontar cualquiera
        Map<Long, Producto> productos = validarExistencia(request.getItems());

        double subtotal = 0;
        for (PedidoRequest.ItemRequest item : request.getItems()) {
            Producto producto = productos.get(item.getProductoId());

            producto.setStock(producto.getStock() - item.getCantidad());
            productoRepository.save(producto);

            PedidoDetalle detalle = new PedidoDetalle();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setImporte(producto.getPrecio() * item.getCantidad());
            pedido.getDetalles().add(detalle);

            subtotal += detalle.getImporte();
        }

        // RN-03: 10 % a mayoristas cuando el subtotal (antes de IVA) es mayor a $5,000.00
        double descuento = 0;
        if ("MAYORISTA".equals(cliente.getTipo()) && subtotal > MONTO_MINIMO_DESCUENTO) {
            descuento = subtotal * DESCUENTO_MAYORISTA;
        }
        // RN-02: IVA sobre (subtotal - descuento). Mismo orden de operaciones que la pantalla de captura,
        // para que el total que ve el vendedor sea igual al que se guarda.
        double iva = (subtotal - descuento) * IVA;
        double total = subtotal - descuento + iva;

        pedido.setSubtotal(subtotal);
        pedido.setIva(iva);
        pedido.setDescuento(descuento);
        pedido.setTotal(total);

        Pedido guardado = pedidoRepository.save(pedido);

        notificacionService.enviarConfirmacion(cliente, guardado);

        return guardado;
    }

    @Transactional
    public Pedido cambiarEstado(Long id, String estado) {
        // Map.of no acepta null en containsKey: se revisa antes
        if (estado == null || !TRANSICIONES.containsKey(estado)) {
            throw new EstadoDesconocidoException(estado, TRANSICIONES.keySet());
        }
        if (CANCELADO.equals(estado)) {
            // Cancelar tambien regresa el inventario: no debe hacerse por fuera de cancelar()
            return cancelar(id);
        }
        Pedido pedido = obtener(id);
        validarTransicion(pedido, estado);
        pedido.setEstado(estado);
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido cancelar(Long id) {
        Pedido pedido = obtener(id);
        validarTransicion(pedido, CANCELADO);
        // RN-04: al cancelar se regresa al inventario lo que se habia descontado
        for (PedidoDetalle detalle : pedido.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
            productoRepository.save(producto);
        }
        pedido.setEstado(CANCELADO);
        return pedidoRepository.save(pedido);
    }

    /**
     * SIG-10: el controller ya valida con Bean Validation (400 por campo). Esta revisión protege el inventario
     * si crear() se llama por otro camino: una cantidad negativa sumaría stock.
     */
    private void validarRequest(PedidoRequest request) {
        if (request.getClienteId() == null) {
            throw new PedidoInvalidoException("Selecciona un cliente.");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new PedidoInvalidoException("Agrega al menos un producto.");
        }
        for (PedidoRequest.ItemRequest item : request.getItems()) {
            if (item.getProductoId() == null) {
                throw new PedidoInvalidoException("Selecciona un producto.");
            }
            if (item.getCantidad() == null || item.getCantidad() < 1) {
                throw new PedidoInvalidoException("La cantidad debe ser al menos 1.");
            }
        }
    }

    /**
     * RN-04 (SIG-8): todos los productos existen y hay existencia para lo que se pide. Si un producto viene
     * en varias partidas, se compara la suma. Devuelve los productos por id para no volver a buscarlos.
     */
    private Map<Long, Producto> validarExistencia(List<PedidoRequest.ItemRequest> items) {
        Map<Long, Producto> productos = new LinkedHashMap<>();
        Map<Long, Integer> solicitado = new LinkedHashMap<>();
        for (PedidoRequest.ItemRequest item : items) {
            Long id = item.getProductoId();
            if (!productos.containsKey(id)) {
                Producto producto = productoRepository.findById(id)
                        .orElseThrow(() -> new PedidoInvalidoException("El producto " + id + " no existe."));
                productos.put(id, producto);
            }
            solicitado.merge(id, item.getCantidad(), Integer::sum);
        }
        for (Map.Entry<Long, Integer> entrada : solicitado.entrySet()) {
            Producto producto = productos.get(entrada.getKey());
            int disponible = producto.getStock() == null ? 0 : producto.getStock();
            if (entrada.getValue() > disponible) {
                throw new ExistenciaInsuficienteException(producto, entrada.getValue(), disponible);
            }
        }
        return productos;
    }

    /** RN-05: solo se permiten las transiciones de {@link #TRANSICIONES}. */
    private void validarTransicion(Pedido pedido, String nuevoEstado) {
        Set<String> permitidos = TRANSICIONES.getOrDefault(pedido.getEstado(), Collections.emptySet());
        if (!permitidos.contains(nuevoEstado)) {
            throw new TransicionInvalidaException(pedido.getFolio(), pedido.getEstado(), nuevoEstado);
        }
    }

    private String generarFolio() {
        long consecutivo = pedidoRepository.count() + 1;
        return "PED-" + String.format("%06d", consecutivo);
    }
}

package com.andina.sigeco.service;

import com.andina.sigeco.dto.PedidoRequest;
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

import java.util.Date;
import java.util.List;

@Service
public class PedidoService {

    public static final double IVA = 0.16;
    public static final double DESCUENTO_MAYORISTA = 0.10;
    public static final double MONTO_MINIMO_DESCUENTO = 5000;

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
        Cliente cliente = clienteRepository.findById(request.getClienteId()).get();

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setFecha(new Date());
        pedido.setEstado("NUEVO");
        pedido.setFolio(generarFolio());

        double subtotal = 0;
        for (PedidoRequest.ItemRequest item : request.getItems()) {
            Producto producto = productoRepository.findById(item.getProductoId()).get();

            // FIXME: validar stock (mcastro 2021)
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

    public Pedido cambiarEstado(Long id, String estado) {
        Pedido pedido = obtener(id);
        pedido.setEstado(estado);
        return pedidoRepository.save(pedido);
    }

    public Pedido cancelar(Long id) {
        Pedido pedido = obtener(id);
        pedido.setEstado("CANCELADO");
        // TODO regresar inventario??
        return pedidoRepository.save(pedido);
    }

    private String generarFolio() {
        long consecutivo = pedidoRepository.count() + 1;
        return "PED-" + String.format("%06d", consecutivo);
    }
}

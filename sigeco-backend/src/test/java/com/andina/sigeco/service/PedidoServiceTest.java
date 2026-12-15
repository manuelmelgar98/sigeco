package com.andina.sigeco.service;

import com.andina.sigeco.dto.PedidoRequest;
import com.andina.sigeco.model.Cliente;
import com.andina.sigeco.model.Pedido;
import com.andina.sigeco.model.Producto;
import com.andina.sigeco.repository.ClienteRepository;
import com.andina.sigeco.repository.PedidoRepository;
import com.andina.sigeco.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de PedidoService (SIG-23).
 * Los valores esperados salen de docs/REGLAS_NEGOCIO.md. Las pruebas que documentan
 * un bug ya reportado estan @Disabled con su ticket: quien lo corrija debe habilitarlas.
 */
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    private static final double TOLERANCIA = 0.001;

    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private NotificacionService notificacionService;

    private PedidoService pedidoService;

    @BeforeEach
    void setUp() {
        pedidoService = new PedidoService(pedidoRepository, clienteRepository,
                productoRepository, notificacionService);
    }

    // ===== crear(): calculo de montos (RN-02, RN-03) =====

    @Test
    void crear_menudeo_calculaMontosSinDescuento() {
        cliente(1L, "MENUDEO");
        producto(10L, 100.0, 50);
        producto(11L, 50.0, 50);
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.crear(request(1L, item(10L, 3), item(11L, 2)));

        assertThat(pedido.getDetalles()).hasSize(2);
        assertThat(pedido.getSubtotal()).isCloseTo(400.0, within(TOLERANCIA));
        assertThat(pedido.getDescuento()).isCloseTo(0.0, within(TOLERANCIA));
        assertThat(pedido.getIva()).isCloseTo(64.0, within(TOLERANCIA));
        assertThat(pedido.getTotal()).isCloseTo(464.0, within(TOLERANCIA));
        assertThat(pedido.getEstado()).isEqualTo("NUEVO");
    }

    @Test
    void crear_mayoristaMuyDebajoDelUmbral_sinDescuento() {
        cliente(1L, "MAYORISTA");
        producto(10L, 100.0, 50);
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.crear(request(1L, item(10L, 10)));

        assertThat(pedido.getSubtotal()).isCloseTo(1000.0, within(TOLERANCIA));
        assertThat(pedido.getDescuento()).isCloseTo(0.0, within(TOLERANCIA));
        assertThat(pedido.getIva()).isCloseTo(160.0, within(TOLERANCIA));
        assertThat(pedido.getTotal()).isCloseTo(1160.0, within(TOLERANCIA));
    }

    @Test
    void crear_mayoristaSobreUmbral_totalConDescuento() {
        cliente(1L, "MAYORISTA");
        producto(10L, 1000.0, 50);
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.crear(request(1L, item(10L, 6)));

        // 6000 - 600 (10 %) + 864 (IVA) = 6264
        assertThat(pedido.getSubtotal()).isCloseTo(6000.0, within(TOLERANCIA));
        assertThat(pedido.getTotal()).isCloseTo(6264.0, within(TOLERANCIA));
    }

    @Test
    @Disabled("Ver SIG-7")
    void crear_mayoristaSobreUmbral_descuentoSobreSubtotalEIvaDespuesDelDescuento() {
        cliente(1L, "MAYORISTA");
        producto(10L, 1000.0, 50);
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.crear(request(1L, item(10L, 6)));

        // RN-03: 10 % sobre el subtotal. RN-02: IVA sobre (subtotal - descuento)
        assertThat(pedido.getDescuento()).isCloseTo(600.0, within(TOLERANCIA));
        assertThat(pedido.getIva()).isCloseTo(864.0, within(TOLERANCIA));
    }

    @Test
    @Disabled("Ver SIG-7")
    void crear_mayoristaConSubtotalBajoUmbralPeroTotalConIvaSobreUmbral_sinDescuento() {
        cliente(1L, "MAYORISTA");
        producto(10L, 100.0, 50);
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.crear(request(1L, item(10L, 45)));

        // Subtotal 4500 <= 5000: no califica, aunque con IVA (5220) supere el umbral
        assertThat(pedido.getSubtotal()).isCloseTo(4500.0, within(TOLERANCIA));
        assertThat(pedido.getDescuento()).isCloseTo(0.0, within(TOLERANCIA));
        assertThat(pedido.getTotal()).isCloseTo(5220.0, within(TOLERANCIA));
    }

    @Test
    @Disabled("Ver SIG-14")
    void crear_montosRedondeadosADosDecimales() {
        cliente(1L, "MENUDEO");
        producto(10L, 19.99, 50);
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.crear(request(1L, item(10L, 1)));

        // RN-02.6: IVA 3.1984 -> 3.20 (half-up); total 19.99 + 3.20 = 23.19
        assertThat(pedido.getIva()).isCloseTo(3.20, within(0.0001));
        assertThat(pedido.getTotal()).isCloseTo(23.19, within(0.0001));
    }

    // ===== crear(): inventario y folio =====

    @Test
    void crear_descuentaElStockDelProducto() {
        cliente(1L, "MENUDEO");
        Producto arroz = producto(10L, 30.0, 10);
        guardarDevuelveElPedido();

        pedidoService.crear(request(1L, item(10L, 3)));

        assertThat(arroz.getStock()).isEqualTo(7);
        verify(productoRepository).save(arroz);
    }

    @Test
    void crear_generaFolioConsecutivo() {
        cliente(1L, "MENUDEO");
        producto(10L, 30.0, 10);
        guardarDevuelveElPedido();
        when(pedidoRepository.count()).thenReturn(41L);

        Pedido pedido = pedidoService.crear(request(1L, item(10L, 1)));

        assertThat(pedido.getFolio()).isEqualTo("PED-000042");
    }

    // ===== Auxiliares =====

    private Cliente cliente(Long id, String tipo) {
        Cliente c = new Cliente();
        c.setId(id);
        c.setNombre("Cliente " + id);
        c.setTipo(tipo);
        c.setEmail("cliente" + id + "@example.com");
        when(clienteRepository.findById(id)).thenReturn(Optional.of(c));
        return c;
    }

    private Producto producto(Long id, double precio, int stock) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre("Producto " + id);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setActivo(true);
        when(productoRepository.findById(id)).thenReturn(Optional.of(p));
        return p;
    }

    private void guardarDevuelveElPedido() {
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private PedidoRequest.ItemRequest item(Long productoId, int cantidad) {
        PedidoRequest.ItemRequest item = new PedidoRequest.ItemRequest();
        item.setProductoId(productoId);
        item.setCantidad(cantidad);
        return item;
    }

    private PedidoRequest request(Long clienteId, PedidoRequest.ItemRequest... items) {
        PedidoRequest request = new PedidoRequest();
        request.setClienteId(clienteId);
        request.setItems(new ArrayList<>(List.of(items)));
        return request;
    }
}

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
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
    void crear_mayoristaConSubtotalExactamenteEnElUmbral_sinDescuento() {
        cliente(1L, "MAYORISTA");
        producto(10L, 500.0, 50);
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.crear(request(1L, item(10L, 10)));

        // RN-03 pide subtotal MAYOR a 5000: en 5000.00 exactos no aplica
        assertThat(pedido.getSubtotal()).isCloseTo(5000.0, within(TOLERANCIA));
        assertThat(pedido.getDescuento()).isCloseTo(0.0, within(TOLERANCIA));
        assertThat(pedido.getIva()).isCloseTo(800.0, within(TOLERANCIA));
        assertThat(pedido.getTotal()).isCloseTo(5800.0, within(TOLERANCIA));
    }

    @Test
    void crear_menudeoSobreUmbral_nuncaTieneDescuento() {
        cliente(1L, "MENUDEO");
        producto(10L, 1000.0, 50);
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.crear(request(1L, item(10L, 6)));

        assertThat(pedido.getDescuento()).isCloseTo(0.0, within(TOLERANCIA));
        assertThat(pedido.getIva()).isCloseTo(960.0, within(TOLERANCIA));
        assertThat(pedido.getTotal()).isCloseTo(6960.0, within(TOLERANCIA));
    }

    /** Pedidos reportados por Contabilidad en SIG-7, con los montos correctos según RN-02 y RN-03. */
    @ParameterizedTest(name = "{0}: subtotal {1}")
    @CsvSource({
            // folio,     precio, cantidad, subtotal, descuento, iva,    total
            "PED-000005,  28.90,  150,      4335.00,  0.00,      693.60, 5028.60",
            "PED-000007,  42.50,  128,      5440.00,  544.00,    783.36, 5679.36",
            "PED-000002,  52.90,  100,      5290.00,  529.00,    761.76, 5522.76"
    })
    void crear_pedidosReportadosEnSig7_calculanSegunRn02YRn03(String folio, double precio, int cantidad,
                                                             double subtotal, double descuento,
                                                             double iva, double total) {
        cliente(1L, "MAYORISTA");
        producto(10L, precio, 500);
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.crear(request(1L, item(10L, cantidad)));

        assertThat(pedido.getSubtotal()).isCloseTo(subtotal, within(TOLERANCIA));
        assertThat(pedido.getDescuento()).isCloseTo(descuento, within(TOLERANCIA));
        assertThat(pedido.getIva()).isCloseTo(iva, within(TOLERANCIA));
        assertThat(pedido.getTotal()).isCloseTo(total, within(TOLERANCIA));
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

    // ===== crear(): casos de error =====

    @Test
    void crear_clienteInexistente_lanzaExcepcionYNoGuarda() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pedidoService.crear(request(99L, item(10L, 1))))
                .isInstanceOf(RuntimeException.class);

        verify(productoRepository, never()).save(any());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crear_productoInexistente_lanzaExcepcionYNoGuardaElPedido() {
        cliente(1L, "MENUDEO");
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pedidoService.crear(request(1L, item(99L, 1))))
                .isInstanceOf(RuntimeException.class);

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crear_clienteSinEmail_guardaElPedidoSinError() {
        // Se usa el NotificacionService real: con el mock no se reproduce el NPE
        pedidoService = new PedidoService(pedidoRepository, clienteRepository,
                productoRepository, new NotificacionService());
        Cliente sinEmail = cliente(1L, "MENUDEO");
        sinEmail.setEmail(null);
        producto(10L, 30.0, 10);
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.crear(request(1L, item(10L, 3)));

        assertThat(pedido.getEstado()).isEqualTo("NUEVO");
        verify(pedidoRepository).save(any(Pedido.class));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -2})
    void crear_cantidadCeroONegativa_lanzaExcepcionYNoCambiaStock(int cantidad) {
        // lenient: la validacion corregida puede ocurrir antes de consultar cliente o producto
        lenient().when(clienteRepository.findById(1L)).thenReturn(Optional.of(nuevoCliente(1L, "MENUDEO")));
        Producto arroz = nuevoProducto(10L, 30.0, 10);
        lenient().when(productoRepository.findById(10L)).thenReturn(Optional.of(arroz));

        assertThatThrownBy(() -> pedidoService.crear(request(1L, item(10L, cantidad))))
                .isInstanceOf(PedidoInvalidoException.class)
                .hasMessage("La cantidad debe ser al menos 1.");

        assertThat(arroz.getStock()).isEqualTo(10);
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crear_cantidadInvalidaEnLaSegundaPartida_noTocaElInventarioDeLaPrimera() {
        lenient().when(clienteRepository.findById(1L)).thenReturn(Optional.of(nuevoCliente(1L, "MENUDEO")));
        Producto arroz = nuevoProducto(10L, 30.0, 10);
        lenient().when(productoRepository.findById(10L)).thenReturn(Optional.of(arroz));

        assertThatThrownBy(() -> pedidoService.crear(request(1L, item(10L, 3), item(11L, -1))))
                .isInstanceOf(PedidoInvalidoException.class);

        // Se valida todo el pedido antes de descontar cualquier partida
        assertThat(arroz.getStock()).isEqualTo(10);
        verify(productoRepository, never()).save(any());
    }

    @Test
    void crear_sinCliente_lanzaPedidoInvalidoSinConsultarNada() {
        assertThatThrownBy(() -> pedidoService.crear(request(null, item(10L, 1))))
                .isInstanceOf(PedidoInvalidoException.class)
                .hasMessage("Selecciona un cliente.");

        verify(clienteRepository, never()).findById(any());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crear_sinPartidas_lanzaPedidoInvalido() {
        PedidoRequest sinPartidas = request(1L);
        PedidoRequest partidasNulas = request(1L);
        partidasNulas.setItems(null);

        for (PedidoRequest r : List.of(sinPartidas, partidasNulas)) {
            assertThatThrownBy(() -> pedidoService.crear(r))
                    .isInstanceOf(PedidoInvalidoException.class)
                    .hasMessage("Agrega al menos un producto.");
        }
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crear_partidaSinProductoOSinCantidad_lanzaPedidoInvalido() {
        assertThatThrownBy(() -> pedidoService.crear(request(1L, item(null, 1))))
                .isInstanceOf(PedidoInvalidoException.class)
                .hasMessage("Selecciona un producto.");

        PedidoRequest.ItemRequest sinCantidad = item(10L, 1);
        sinCantidad.setCantidad(null);
        assertThatThrownBy(() -> pedidoService.crear(request(1L, sinCantidad)))
                .isInstanceOf(PedidoInvalidoException.class)
                .hasMessage("La cantidad debe ser al menos 1.");

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crear_cantidadMayorAlStock_lanzaExcepcionYNoCambiaStock() {
        lenient().when(clienteRepository.findById(1L)).thenReturn(Optional.of(nuevoCliente(1L, "MENUDEO")));
        Producto arroz = nuevoProducto(10L, 30.0, 2);
        lenient().when(productoRepository.findById(10L)).thenReturn(Optional.of(arroz));

        // RN-04: no se vende mas de lo que hay en existencia
        assertThatThrownBy(() -> pedidoService.crear(request(1L, item(10L, 5))))
                .isInstanceOf(ExistenciaInsuficienteException.class)
                .hasMessage("No hay existencia suficiente de Producto 10: se pidieron 5 y hay 2.");

        assertThat(arroz.getStock()).isEqualTo(2);
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crear_cantidadIgualAlStock_seVendeYQuedaEnCero() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(nuevoCliente(1L, "MENUDEO")));
        Producto papel = nuevoProducto(12L, 89.0, 8);
        papel.setCodigo("PAP-001");
        when(productoRepository.findById(12L)).thenReturn(Optional.of(papel));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido pedido = pedidoService.crear(request(1L, item(12L, 8)));

        assertThat(papel.getStock()).isZero();
        assertThat(pedido.getDetalles()).hasSize(1);
        verify(productoRepository).save(papel);
    }

    @Test
    void crear_segundaPartidaSinExistencia_noDescuentaNingunaPartida() {
        lenient().when(clienteRepository.findById(1L)).thenReturn(Optional.of(nuevoCliente(1L, "MENUDEO")));
        Producto arroz = nuevoProducto(10L, 30.0, 100);
        Producto papel = nuevoProducto(12L, 89.0, 8);
        papel.setCodigo("PAP-001");
        papel.setNombre("Papel higiénico 12 rollos");
        when(productoRepository.findById(10L)).thenReturn(Optional.of(arroz));
        when(productoRepository.findById(12L)).thenReturn(Optional.of(papel));

        assertThatThrownBy(() -> pedidoService.crear(request(1L, item(10L, 3), item(12L, 20))))
                .isInstanceOf(ExistenciaInsuficienteException.class)
                .hasMessage("No hay existencia suficiente de PAP-001 Papel higiénico 12 rollos: se pidieron 20 y hay 8.");

        assertThat(arroz.getStock()).isEqualTo(100);
        assertThat(papel.getStock()).isEqualTo(8);
        verify(productoRepository, never()).save(any());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crear_mismoProductoEnVariasPartidas_comparaLaSumaContraElStock() {
        lenient().when(clienteRepository.findById(1L)).thenReturn(Optional.of(nuevoCliente(1L, "MENUDEO")));
        Producto papel = nuevoProducto(12L, 89.0, 8);
        when(productoRepository.findById(12L)).thenReturn(Optional.of(papel));

        // 5 + 5 = 10 > 8, aunque cada partida por separado sí cabe
        assertThatThrownBy(() -> pedidoService.crear(request(1L, item(12L, 5), item(12L, 5))))
                .isInstanceOf(ExistenciaInsuficienteException.class)
                .hasMessageContaining("se pidieron 10 y hay 8");

        assertThat(papel.getStock()).isEqualTo(8);
        verify(productoRepository, never()).save(any());
    }

    @Test
    void crear_productoInexistente_lanzaPedidoInvalidoYNoDescuentaNada() {
        lenient().when(clienteRepository.findById(1L)).thenReturn(Optional.of(nuevoCliente(1L, "MENUDEO")));
        Producto arroz = nuevoProducto(10L, 30.0, 100);
        when(productoRepository.findById(10L)).thenReturn(Optional.of(arroz));
        when(productoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pedidoService.crear(request(1L, item(10L, 3), item(999L, 1))))
                .isInstanceOf(PedidoInvalidoException.class)
                .hasMessage("El producto 999 no existe.");

        assertThat(arroz.getStock()).isEqualTo(100);
        verify(productoRepository, never()).save(any());
        verify(pedidoRepository, never()).save(any());
    }

    // ===== listar(), obtener() =====

    @Test
    void listar_ordenaPorFechaDescendente() {
        pedidoService.listar();

        verify(pedidoRepository).findAll(Sort.by(Sort.Direction.DESC, "fecha"));
    }

    @Test
    void obtener_pedidoInexistente_lanzaExcepcion() {
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pedidoService.obtener(99L))
                .isInstanceOf(RuntimeException.class);
    }

    // ===== cancelar(), cambiarEstado() (RN-04, RN-05) =====

    @Test
    void cancelar_pedidoNuevo_quedaCancelado() {
        Pedido pedido = pedidoExistente(5L, "NUEVO");
        guardarDevuelveElPedido();

        Pedido cancelado = pedidoService.cancelar(5L);

        assertThat(cancelado.getEstado()).isEqualTo("CANCELADO");
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void cancelar_regresaLaMercanciaAlInventario() {
        Pedido pedido = pedidoExistente(5L, "NUEVO");
        Producto arroz = nuevoProducto(10L, 30.0, 7);
        PedidoDetalle detalle = new PedidoDetalle();
        detalle.setPedido(pedido);
        detalle.setProducto(arroz);
        detalle.setCantidad(3);
        pedido.getDetalles().add(detalle);
        guardarDevuelveElPedido();

        pedidoService.cancelar(5L);

        // RN-04: cancelar restaura el stock (7 + 3)
        assertThat(arroz.getStock()).isEqualTo(10);
    }

    @Test
    void cambiarEstado_nuevoAEnviado_actualizaElEstado() {
        pedidoExistente(5L, "NUEVO");
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.cambiarEstado(5L, "ENVIADO");

        assertThat(pedido.getEstado()).isEqualTo("ENVIADO");
    }

    @Test
    void cancelar_pedidoEntregado_lanzaExcepcionYNoCambiaEstado() {
        Pedido pedido = pedidoExistente(5L, "ENTREGADO");

        assertThatThrownBy(() -> pedidoService.cancelar(5L))
                .isInstanceOf(RuntimeException.class);

        assertThat(pedido.getEstado()).isEqualTo("ENTREGADO");
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void cambiarEstado_pedidoCancelado_lanzaExcepcionYNoCambiaEstado() {
        Pedido pedido = pedidoExistente(5L, "CANCELADO");

        assertThatThrownBy(() -> pedidoService.cambiarEstado(5L, "NUEVO"))
                .isInstanceOf(RuntimeException.class);

        assertThat(pedido.getEstado()).isEqualTo("CANCELADO");
        verify(pedidoRepository, never()).save(any());
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({"NUEVO, ENVIADO", "ENVIADO, ENTREGADO"})
    void cambiarEstado_transicionValida_actualizaElEstado(String actual, String nuevo) {
        pedidoExistente(5L, actual);
        guardarDevuelveElPedido();

        Pedido pedido = pedidoService.cambiarEstado(5L, nuevo);

        assertThat(pedido.getEstado()).isEqualTo(nuevo);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "NUEVO, NUEVO", "NUEVO, ENTREGADO",
            "ENVIADO, NUEVO", "ENVIADO, ENVIADO",
            "ENTREGADO, NUEVO", "ENTREGADO, ENVIADO", "ENTREGADO, ENTREGADO",
            "CANCELADO, NUEVO", "CANCELADO, ENVIADO", "CANCELADO, ENTREGADO"
    })
    void cambiarEstado_transicionInvalida_lanzaTransicionInvalidaYNoGuarda(String actual, String nuevo) {
        Pedido pedido = pedidoExistente(5L, actual);

        assertThatThrownBy(() -> pedidoService.cambiarEstado(5L, nuevo))
                .isInstanceOf(TransicionInvalidaException.class)
                .hasMessage("No se puede cambiar el pedido PED-000005 de " + actual + " a " + nuevo + ".");

        assertThat(pedido.getEstado()).isEqualTo(actual);
        verify(pedidoRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ENTREGADO", "CANCELADO"})
    void cancelar_pedidoEnEstadoFinal_lanzaTransicionInvalidaYNoTocaElInventario(String estadoFinal) {
        Pedido pedido = pedidoExistente(5L, estadoFinal);
        Producto arroz = conPartida(pedido, 10L, 7, 3);

        assertThatThrownBy(() -> pedidoService.cancelar(5L))
                .isInstanceOf(TransicionInvalidaException.class);

        // En particular, cancelar dos veces no regresa el stock dos veces
        assertThat(arroz.getStock()).isEqualTo(7);
        verify(productoRepository, never()).save(any());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void cancelar_pedidoEnviadoConVariasPartidas_regresaElStockDeCadaUna() {
        Pedido pedido = pedidoExistente(5L, "ENVIADO");
        Producto arroz = conPartida(pedido, 10L, 7, 3);
        Producto frijol = conPartida(pedido, 11L, 0, 12);
        guardarDevuelveElPedido();

        Pedido cancelado = pedidoService.cancelar(5L);

        assertThat(cancelado.getEstado()).isEqualTo("CANCELADO");
        assertThat(arroz.getStock()).isEqualTo(10);
        assertThat(frijol.getStock()).isEqualTo(12);
        verify(productoRepository).save(arroz);
        verify(productoRepository).save(frijol);
    }

    @Test
    void cambiarEstado_aCancelado_regresaElStockComoCancelar() {
        Pedido pedido = pedidoExistente(5L, "NUEVO");
        Producto arroz = conPartida(pedido, 10L, 7, 3);
        guardarDevuelveElPedido();

        Pedido cancelado = pedidoService.cambiarEstado(5L, "CANCELADO");

        assertThat(cancelado.getEstado()).isEqualTo("CANCELADO");
        assertThat(arroz.getStock()).isEqualTo(10);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"FOO", "enviado"})
    void cambiarEstado_estadoDesconocido_lanzaEstadoDesconocidoSinConsultarElPedido(String estado) {
        assertThatThrownBy(() -> pedidoService.cambiarEstado(5L, estado))
                .isInstanceOf(EstadoDesconocidoException.class)
                .hasMessageContaining("CANCELADO, ENTREGADO, ENVIADO, NUEVO");

        verify(pedidoRepository, never()).findById(any());
        verify(pedidoRepository, never()).save(any());
    }

    // ===== Auxiliares =====

    /** Agrega al pedido una partida de {@code cantidad} piezas de un producto con {@code stock} actual. */
    private Producto conPartida(Pedido pedido, Long productoId, int stock, int cantidad) {
        Producto producto = nuevoProducto(productoId, 30.0, stock);
        PedidoDetalle detalle = new PedidoDetalle();
        detalle.setPedido(pedido);
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        pedido.getDetalles().add(detalle);
        return producto;
    }

    private Cliente nuevoCliente(Long id, String tipo) {
        Cliente c = new Cliente();
        c.setId(id);
        c.setNombre("Cliente " + id);
        c.setTipo(tipo);
        c.setEmail("cliente" + id + "@example.com");
        return c;
    }

    private Cliente cliente(Long id, String tipo) {
        Cliente c = nuevoCliente(id, tipo);
        when(clienteRepository.findById(id)).thenReturn(Optional.of(c));
        return c;
    }

    private Producto nuevoProducto(Long id, double precio, int stock) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre("Producto " + id);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setActivo(true);
        return p;
    }

    private Producto producto(Long id, double precio, int stock) {
        Producto p = nuevoProducto(id, precio, stock);
        when(productoRepository.findById(id)).thenReturn(Optional.of(p));
        return p;
    }

    private Pedido pedidoExistente(Long id, String estado) {
        Pedido p = new Pedido();
        p.setId(id);
        p.setFolio("PED-" + String.format("%06d", id));
        p.setEstado(estado);
        when(pedidoRepository.findById(id)).thenReturn(Optional.of(p));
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

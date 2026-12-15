package com.andina.sigeco.service;

import com.andina.sigeco.dto.PedidoRequest;
import com.andina.sigeco.repository.PedidoRepository;
import com.andina.sigeco.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

/**
 * Prueba de integracion de la transaccion de PedidoService.crear() (SIG-4).
 * Usa el contexto de Spring y H2 porque @Transactional solo aplica a traves del proxy de Spring:
 * con Mockito no se puede comprobar el rollback.
 *
 * La clase NO es @Transactional a proposito: si lo fuera, crear() se uniria a la transaccion
 * de la prueba y lo que se lee al final no reflejaria el rollback real.
 */
@SpringBootTest
class PedidoServiceIntegrationTest {

    private static final long CLIENTE_DON_CHUY = 1L;
    private static final long PRODUCTO_ARROZ = 2L;

    @Autowired
    private PedidoService pedidoService;
    @Autowired
    private PedidoRepository pedidoRepository;
    @Autowired
    private ProductoRepository productoRepository;

    @MockBean
    private NotificacionService notificacionService;

    @Test
    void crear_siFallaLaNotificacion_noQuedaPedidoNiStockDescontado() {
        long pedidosAntes = pedidoRepository.count();
        int stockAntes = productoRepository.findById(PRODUCTO_ARROZ).get().getStock();
        doThrow(new RuntimeException("SMTP caido"))
                .when(notificacionService).enviarConfirmacion(any(), any());

        assertThatThrownBy(() -> pedidoService.crear(request(CLIENTE_DON_CHUY, PRODUCTO_ARROZ, 3)))
                .hasMessage("SMTP caido");

        assertThat(pedidoRepository.count()).isEqualTo(pedidosAntes);
        assertThat(productoRepository.findById(PRODUCTO_ARROZ).get().getStock()).isEqualTo(stockAntes);
    }

    private PedidoRequest request(Long clienteId, Long productoId, int cantidad) {
        PedidoRequest.ItemRequest item = new PedidoRequest.ItemRequest();
        item.setProductoId(productoId);
        item.setCantidad(cantidad);
        PedidoRequest request = new PedidoRequest();
        request.setClienteId(clienteId);
        request.setItems(new ArrayList<>(List.of(item)));
        return request;
    }
}

package com.andina.sigeco.controller;

import com.andina.sigeco.config.JwtUtil;
import com.andina.sigeco.repository.PedidoRepository;
import com.andina.sigeco.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SIG-9: respuestas HTTP de cancelar y /estado con los datos de data.sql.
 * Es @Transactional para que cada prueba deshaga sus cambios en la BD.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PedidoControllerEstadosIntegrationTest {

    // data.sql: PED-000001 (id 1) ENTREGADO; PED-000009 (id 9) NUEVO con 10 x producto 5 y 5 x producto 13
    private static final long PEDIDO_ENTREGADO = 1L;
    private static final long PEDIDO_NUEVO = 9L;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private PedidoRepository pedidoRepository;
    @Autowired
    private ProductoRepository productoRepository;

    private String token;

    @BeforeEach
    void setUp() {
        token = "Bearer " + jwtUtil.generarToken("admin");
    }

    @Test
    void cancelar_pedidoEntregado_responde409ConMensajeYNoLoCambia() throws Exception {
        mockMvc.perform(put("/api/pedidos/{id}/cancelar", PEDIDO_ENTREGADO).header("Authorization", token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("No se puede cambiar el pedido PED-000001 de ENTREGADO a CANCELADO."));

        assertThat(pedidoRepository.findById(PEDIDO_ENTREGADO).get().getEstado()).isEqualTo("ENTREGADO");
    }

    @Test
    void cambiarEstado_estadoDesconocido_responde400ConMensaje() throws Exception {
        mockMvc.perform(put("/api/pedidos/{id}/estado", PEDIDO_NUEVO).param("estado", "FOO").header("Authorization", token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El estado 'FOO' no existe. Estados válidos: CANCELADO, ENTREGADO, ENVIADO, NUEVO."));
    }

    @Test
    void cancelar_pedidoNuevo_responde200YRegresaElStock() throws Exception {
        int harinaAntes = productoRepository.findById(5L).get().getStock();
        int salAntes = productoRepository.findById(13L).get().getStock();

        mockMvc.perform(put("/api/pedidos/{id}/cancelar", PEDIDO_NUEVO).header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));

        assertThat(productoRepository.findById(5L).get().getStock()).isEqualTo(harinaAntes + 10);
        assertThat(productoRepository.findById(13L).get().getStock()).isEqualTo(salAntes + 5);
    }
}

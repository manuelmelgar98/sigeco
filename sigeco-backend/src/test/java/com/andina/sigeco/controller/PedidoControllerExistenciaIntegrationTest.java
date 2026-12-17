package com.andina.sigeco.controller;

import com.andina.sigeco.config.JwtUtil;
import com.andina.sigeco.repository.PedidoRepository;
import com.andina.sigeco.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SIG-8 / RN-04: POST /api/pedidos no vende más de lo que hay en existencia y, si alguna partida falla,
 * no descuenta ninguna. Es @Transactional para que cada prueba deshaga sus cambios en la BD.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PedidoControllerExistenciaIntegrationTest {

    // data.sql: producto 2 = Arroz 1kg (stock 500), producto 12 = PAP-001 Papel higiénico (stock 8)
    private static final long ARROZ = 2L;
    private static final long PAPEL = 12L;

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
    void crear_sinExistenciaSuficiente_responde409ConElProductoYNoTocaElInventario() throws Exception {
        long pedidosAntes = pedidoRepository.count();

        crear("{\"clienteId\":1,\"items\":[{\"productoId\":2,\"cantidad\":3},{\"productoId\":12,\"cantidad\":20}]}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value(
                        "No hay existencia suficiente de PAP-001 Papel higiénico 12 rollos: se pidieron 20 y hay 8."));

        assertThat(pedidoRepository.count()).isEqualTo(pedidosAntes);
        assertThat(stock(ARROZ)).isEqualTo(500);
        assertThat(stock(PAPEL)).isEqualTo(8);
    }

    @Test
    void crear_productoInexistente_responde400YNoTocaElInventario() throws Exception {
        long pedidosAntes = pedidoRepository.count();

        crear("{\"clienteId\":1,\"items\":[{\"productoId\":2,\"cantidad\":3},{\"productoId\":999,\"cantidad\":1}]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El producto 999 no existe."));

        assertThat(pedidoRepository.count()).isEqualTo(pedidosAntes);
        assertThat(stock(ARROZ)).isEqualTo(500);
    }

    @Test
    void crear_todaLaExistencia_responde200YQuedaEnCero() throws Exception {
        crear("{\"clienteId\":1,\"items\":[{\"productoId\":12,\"cantidad\":8}]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("NUEVO"));

        assertThat(stock(PAPEL)).isZero();
    }

    private ResultActions crear(String json) throws Exception {
        return mockMvc.perform(post("/api/pedidos").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private int stock(long productoId) {
        return productoRepository.findById(productoId).get().getStock();
    }
}

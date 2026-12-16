package com.andina.sigeco.controller;

import com.andina.sigeco.config.JwtUtil;
import com.andina.sigeco.repository.PedidoRepository;
import com.andina.sigeco.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SIG-10: POST /api/pedidos rechaza los datos inválidos con 400 y un mensaje por campo.
 * Es @Transactional para que cada prueba deshaga sus cambios en la BD.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PedidoControllerValidacionIntegrationTest {

    // data.sql: producto 2 = Arroz 1kg
    private static final long ARROZ = 2L;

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

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
            "cantidad negativa | {\"clienteId\":1,\"items\":[{\"productoId\":2,\"cantidad\":-50}]} | items[0].cantidad | La cantidad debe ser al menos 1.",
            "cantidad cero     | {\"clienteId\":1,\"items\":[{\"productoId\":2,\"cantidad\":0}]}   | items[0].cantidad | La cantidad debe ser al menos 1.",
            "cantidad nula     | {\"clienteId\":1,\"items\":[{\"productoId\":2}]}                  | items[0].cantidad | Captura la cantidad.",
            "sin cliente       | {\"items\":[{\"productoId\":2,\"cantidad\":1}]}                   | clienteId         | Selecciona un cliente.",
            "sin partidas      | {\"clienteId\":1,\"items\":[]}                                    | items             | Agrega al menos un producto.",
            "partidas nulas    | {\"clienteId\":1}                                                 | items             | Agrega al menos un producto.",
            "producto nulo     | {\"clienteId\":1,\"items\":[{\"cantidad\":1}]}                    | items[0].productoId | Selecciona un producto."
    })
    void crear_datosInvalidos_responde400ConMensajePorCampoYNoGuardaNada(String caso, String json,
                                                                        String campo, String mensaje) throws Exception {
        long pedidosAntes = pedidoRepository.count();
        int arrozAntes = productoRepository.findById(ARROZ).get().getStock();

        mockMvc.perform(post("/api/pedidos").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Revisa los datos marcados."))
                .andExpect(jsonPath("$.errores['" + campo + "']").value(mensaje));

        assertThat(pedidoRepository.count()).isEqualTo(pedidosAntes);
        assertThat(productoRepository.findById(ARROZ).get().getStock()).isEqualTo(arrozAntes);
    }

    @Test
    void crear_variosCamposInvalidos_reportaCadaUno() throws Exception {
        mockMvc.perform(post("/api/pedidos").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"cantidad\":0}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.clienteId").value("Selecciona un cliente."))
                .andExpect(jsonPath("$.errores['items[0].productoId']").value("Selecciona un producto."))
                .andExpect(jsonPath("$.errores['items[0].cantidad']").value("La cantidad debe ser al menos 1."));
    }

    @Test
    void crear_pedidoValido_responde200() throws Exception {
        mockMvc.perform(post("/api/pedidos").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":1,\"items\":[{\"productoId\":2,\"cantidad\":3}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("NUEVO"));
    }
}

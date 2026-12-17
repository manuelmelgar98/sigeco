package com.andina.sigeco.controller;

import com.andina.sigeco.config.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SIG-11: convención de paginación de GET /api/clientes. {@code pagina} cuenta desde 0 (Spring Data),
 * {@code tamanio} va de 1 a 100 y el orden es alfabético por nombre. data.sql tiene 25 clientes.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ClienteControllerPaginacionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtUtil jwtUtil;

    private String token;

    @BeforeEach
    void setUp() {
        token = "Bearer " + jwtUtil.generarToken("admin");
    }

    @Test
    void listar_paginaCero_esLaPrimeraEnOrdenAlfabetico() throws Exception {
        listar("pagina=0&tamanio=10")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.content[0].nombre").value("Abarrotes Don Chuy"));
    }

    @Test
    void listar_sinParametros_usaPaginaCeroYTamanioDiez() throws Exception {
        listar("")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.content[0].nombre").value("Abarrotes Don Chuy"));
    }

    @Test
    void listar_ultimaPagina_traeLosCincoRestantes() throws Exception {
        listar("pagina=2&tamanio=10")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.last").value(true));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
            "pagina=-1           | La página empieza en 0",
            "tamanio=0           | El tamaño de página debe estar entre 1 y 100",
            "tamanio=101         | El tamaño de página debe estar entre 1 y 100",
            "pagina=0&tamanio=-5 | El tamaño de página debe estar entre 1 y 100"
    })
    void listar_parametrosFueraDeRango_responde400ConMensaje(String query, String mensaje) throws Exception {
        listar(query)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", startsWith(mensaje)));
    }

    private ResultActions listar(String query) throws Exception {
        return mockMvc.perform(get("/api/clientes?" + query).header("Authorization", token));
    }
}

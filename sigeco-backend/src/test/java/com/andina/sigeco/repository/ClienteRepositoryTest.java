package com.andina.sigeco.repository;

import com.andina.sigeco.model.Cliente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * Pruebas de integracion de la busqueda de clientes contra H2 con los datos de data.sql (25 clientes).
 * Demuestran que la busqueda no es vulnerable a inyeccion SQL (SIG-6 / AUD-2026-014).
 */
@DataJpaTest
class ClienteRepositoryTest {

    private static final long TOTAL_CLIENTES = 25;

    @Autowired
    private ClienteRepository clienteRepository;

    @Test
    void buscar_payloadPoC_noDevuelveResultados() {
        List<Cliente> resultado = clienteRepository.buscar("' OR '1'='1");

        assertThat(resultado).isEmpty();
    }

    @Test
    void buscar_payloadDropTable_noFallaYNoBorraDatos() {
        assertThatCode(() -> clienteRepository.buscar("'; DROP TABLE cliente; --"))
                .doesNotThrowAnyException();

        assertThat(clienteRepository.count()).isEqualTo(TOTAL_CLIENTES);
    }

    @Test
    void buscar_porNombre_devuelveCoincidencias() {
        List<Cliente> resultado = clienteRepository.buscar("Abarrotes");

        assertThat(resultado)
                .hasSize(6)
                .allMatch(c -> c.getNombre().contains("Abarrotes"));
    }

    @Test
    void buscar_porRfc_devuelveElCliente() {
        List<Cliente> resultado = clienteRepository.buscar("CBA1203154T7");

        assertThat(resultado)
                .extracting(Cliente::getNombre)
                .containsExactly("Comercializadora del Bajío");
    }
}

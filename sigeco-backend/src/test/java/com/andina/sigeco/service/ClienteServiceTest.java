package com.andina.sigeco.service;

import com.andina.sigeco.model.Cliente;
import com.andina.sigeco.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas de ClienteService (SIG-37).
 * Cubren el comportamiento que antes dependia de commons-lang StringUtils.
 */
@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", " \n "})
    void buscar_sinTexto_listaTodos(String texto) {
        List<Cliente> todos = Collections.singletonList(new Cliente());
        when(clienteRepository.findAll()).thenReturn(todos);

        List<Cliente> resultado = clienteService.buscar(texto);

        assertSame(todos, resultado);
        verify(clienteRepository, never()).buscar(anyString());
    }

    @Test
    void buscar_conTexto_usaBusquedaDelRepositorio() {
        List<Cliente> encontrados = Collections.singletonList(new Cliente());
        when(clienteRepository.buscar("andina")).thenReturn(encontrados);

        List<Cliente> resultado = clienteService.buscar("andina");

        assertSame(encontrados, resultado);
        verify(clienteRepository, never()).findAll();
    }

    @Test
    void guardar_rfcEnMinusculas_quedaEnMayusculas() {
        Cliente cliente = new Cliente();
        cliente.setRfc("abc010203xy1");
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente guardado = clienteService.guardar(cliente);

        assertEquals("ABC010203XY1", guardado.getRfc());
    }

    @Test
    void guardar_rfcNulo_noFalla() {
        Cliente cliente = new Cliente();
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente guardado = clienteService.guardar(cliente);

        assertNull(guardado.getRfc());
    }
}

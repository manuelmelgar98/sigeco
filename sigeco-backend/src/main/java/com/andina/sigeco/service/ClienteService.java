package com.andina.sigeco.service;

import com.andina.sigeco.exception.ParametroInvalidoException;
import com.andina.sigeco.model.Cliente;
import com.andina.sigeco.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    /** Tamaño máximo de página de la API (SIG-11). */
    static final int TAMANIO_MAXIMO = 100;

    /**
     * Convención de paginación de la API (SIG-11): {@code pagina} cuenta desde 0, como Spring Data
     * ({@code 0..totalPages-1}), y {@code tamanio} va de 1 a {@link #TAMANIO_MAXIMO}. La pantalla muestra
     * las páginas desde 1 y hace la conversión al llamar.
     */
    public Page<Cliente> listar(int pagina, int tamanio) {
        if (pagina < 0) {
            throw new ParametroInvalidoException("La página empieza en 0 y no puede ser negativa (se recibió " + pagina + ").");
        }
        if (tamanio < 1 || tamanio > TAMANIO_MAXIMO) {
            throw new ParametroInvalidoException("El tamaño de página debe estar entre 1 y " + TAMANIO_MAXIMO
                    + " (se recibió " + tamanio + ").");
        }
        return clienteRepository.findAll(PageRequest.of(pagina, tamanio, Sort.by("nombre")));
    }

    public List<Cliente> buscar(String texto) {
        if (!StringUtils.hasText(texto)) {
            return clienteRepository.findAll();
        }
        return clienteRepository.buscar(texto);
    }

    public Cliente obtener(Long id) {
        return clienteRepository.findById(id).get();
    }

    public Cliente guardar(Cliente cliente) {
        String rfc = cliente.getRfc();
        cliente.setRfc(rfc == null ? null : rfc.toUpperCase());
        if (cliente.getId() == null) {
            cliente.setFechaAlta(new Date());
            cliente.setActivo(true);
        }
        // TODO validar RFC (pendiente, lo pidio contabilidad)
        return clienteRepository.save(cliente);
    }
}

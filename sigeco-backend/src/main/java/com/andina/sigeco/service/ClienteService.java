package com.andina.sigeco.service;

import com.andina.sigeco.model.Cliente;
import com.andina.sigeco.repository.ClienteRepository;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    public Page<Cliente> listar(int pagina, int tamanio) {
        return clienteRepository.findAll(PageRequest.of(pagina, tamanio, Sort.by("nombre")));
    }

    public List<Cliente> buscar(String texto) {
        if (StringUtils.isBlank(texto)) {
            return clienteRepository.findAll();
        }
        return clienteRepository.buscar(texto);
    }

    public Cliente obtener(Long id) {
        return clienteRepository.findById(id).get();
    }

    public Cliente guardar(Cliente cliente) {
        cliente.setRfc(StringUtils.upperCase(cliente.getRfc()));
        if (cliente.getId() == null) {
            cliente.setFechaAlta(new Date());
            cliente.setActivo(true);
        }
        // TODO validar RFC (pendiente, lo pidio contabilidad)
        return clienteRepository.save(cliente);
    }
}

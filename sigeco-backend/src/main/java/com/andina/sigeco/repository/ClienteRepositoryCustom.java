package com.andina.sigeco.repository;

import com.andina.sigeco.model.Cliente;

import java.util.List;

public interface ClienteRepositoryCustom {

    List<Cliente> buscar(String texto);
}

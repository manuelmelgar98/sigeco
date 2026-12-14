package com.andina.sigeco.repository;

import com.andina.sigeco.model.Cliente;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * Busqueda "rapida" de clientes.
 * Se hizo con query nativa porque el JPQL era muy lento en Oracle (2019 - jperez)
 */
public class ClienteRepositoryImpl implements ClienteRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    @SuppressWarnings("unchecked")
    public List<Cliente> buscar(String texto) {
        String sql = "SELECT * FROM cliente WHERE nombre LIKE '%" + texto + "%' OR rfc LIKE '%" + texto + "%'";
        return em.createNativeQuery(sql, Cliente.class).getResultList();
    }
}

package com.andina.sigeco.repository;

import com.andina.sigeco.model.Cliente;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.List;

/**
 * Busqueda de clientes por nombre o RFC.
 * Usa JPQL con parametros para evitar inyeccion SQL (SIG-6 / AUD-2026-014).
 */
public class ClienteRepositoryImpl implements ClienteRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Cliente> buscar(String texto) {
        String jpql = "SELECT c FROM Cliente c " +
                      "WHERE c.nombre LIKE :texto " +
                      "OR c.rfc LIKE :texto";
        TypedQuery<Cliente> query = em.createQuery(jpql, Cliente.class);
        query.setParameter("texto", "%" + texto + "%");
        return query.getResultList();
    }
}

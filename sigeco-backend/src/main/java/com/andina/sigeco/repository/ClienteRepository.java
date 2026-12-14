package com.andina.sigeco.repository;

import com.andina.sigeco.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long>, ClienteRepositoryCustom {

    Cliente findByRfc(String rfc);
}

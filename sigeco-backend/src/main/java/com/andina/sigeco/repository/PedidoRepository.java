package com.andina.sigeco.repository;

import com.andina.sigeco.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByClienteId(Long clienteId);

    @Query("select p from Pedido p where p.fecha >= :inicio and p.fecha < :fin and p.estado <> 'CANCELADO'")
    List<Pedido> buscarParaReporte(@Param("inicio") Date inicio, @Param("fin") Date fin);
}

package com.andina.sigeco.service;

import com.andina.sigeco.dto.ReporteVentasDTO;
import com.andina.sigeco.model.Cliente;
import com.andina.sigeco.model.Pedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Limites del mes en el reporte de ventas contra la base de datos (SIG-5, RN-08).
 * Usa enero 2027, que no tiene pedidos en data.sql, para controlar exactamente que hay en el mes.
 */
@DataJpaTest
@Import(ReporteService.class)
class ReporteServiceDataJpaTest {

    @Autowired
    private ReporteService reporteService;
    @Autowired
    private TestEntityManager em;

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = em.find(Cliente.class, 1L);
    }

    @Test
    void ventasMensuales_incluyePrimerYUltimoSegundoDelMes() {
        pedido("TST-PRIMER-SEG", LocalDateTime.of(2027, 1, 1, 0, 0, 0), "ENTREGADO", 100.00);
        pedido("TST-ULTIMO-SEG", LocalDateTime.of(2027, 1, 31, 23, 59, 59), "NUEVO", 200.00);

        ReporteVentasDTO reporte = reporteService.ventasMensuales(2027, 1);

        assertThat(reporte.getFolios()).containsExactlyInAnyOrder("TST-PRIMER-SEG", "TST-ULTIMO-SEG");
        assertThat(reporte.getTotalVentas()).isCloseTo(300.00, within(0.001));
    }

    @Test
    void ventasMensuales_excluyeMesesVecinosYCancelados() {
        pedido("TST-DIC-ULTIMO", LocalDateTime.of(2026, 12, 31, 23, 59, 59), "ENTREGADO", 10.00);
        pedido("TST-ENE-MEDIO", LocalDateTime.of(2027, 1, 15, 12, 0, 0), "ENTREGADO", 20.00);
        pedido("TST-ENE-CANCEL", LocalDateTime.of(2027, 1, 20, 12, 0, 0), "CANCELADO", 30.00);
        pedido("TST-FEB-PRIMER", LocalDateTime.of(2027, 2, 1, 0, 0, 0), "ENTREGADO", 40.00);

        ReporteVentasDTO reporte = reporteService.ventasMensuales(2027, 1);

        assertThat(reporte.getFolios()).containsExactly("TST-ENE-MEDIO");
        assertThat(reporte.getNumeroPedidos()).isEqualTo(1);
    }

    @Test
    void ventasMensuales_noviembre2026_cuadraConContabilidad() {
        // Datos de data.sql: PED-000003, 004, 005 y 007 (el 006 esta cancelado)
        ReporteVentasDTO reporte = reporteService.ventasMensuales(2026, 11);

        assertThat(reporte.getFolios())
                .containsExactlyInAnyOrder("PED-000003", "PED-000004", "PED-000005", "PED-000007");
        assertThat(reporte.getTotalVentas()).isCloseTo(15860.10, within(0.001));
    }

    private void pedido(String folio, LocalDateTime fecha, String estado, double total) {
        Pedido p = new Pedido();
        p.setFolio(folio);
        p.setCliente(cliente);
        p.setFecha(Date.from(fecha.atZone(ZoneId.systemDefault()).toInstant()));
        p.setEstado(estado);
        p.setSubtotal(total);
        p.setIva(0.0);
        p.setDescuento(0.0);
        p.setTotal(total);
        em.persist(p);
    }
}

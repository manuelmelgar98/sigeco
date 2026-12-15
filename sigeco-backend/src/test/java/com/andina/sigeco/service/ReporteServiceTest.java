package com.andina.sigeco.service;

import com.andina.sigeco.dto.ReporteVentasDTO;
import com.andina.sigeco.model.Pedido;
import com.andina.sigeco.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del rango de fechas del reporte mensual (SIG-5, RN-08).
 */
@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    private ReporteService reporteService;

    @BeforeEach
    void setUp() {
        reporteService = new ReporteService(pedidoRepository);
    }

    @ParameterizedTest(name = "{1}/{0}: hasta {4}")
    @CsvSource({
            // anio, mes,  fin consultado (exclusivo), fechaInicio mostrada, fechaFin mostrada
            "2026, 2,  2026-03-01T00:00, 01/02/2026 00:00:00, 28/02/2026 23:59:59",   // 28 dias
            "2028, 2,  2028-03-01T00:00, 01/02/2028 00:00:00, 29/02/2028 23:59:59",   // 29 dias (bisiesto)
            "2026, 11, 2026-12-01T00:00, 01/11/2026 00:00:00, 30/11/2026 23:59:59",   // 30 dias
            "2026, 12, 2027-01-01T00:00, 01/12/2026 00:00:00, 31/12/2026 23:59:59"    // 31 dias, cambio de anio
    })
    void ventasMensuales_consultaDelPrimerInstanteDelMesAlInicioDelSiguiente(
            int anio, int mes, String finEsperado, String fechaInicioMostrada, String fechaFinMostrada) {
        when(pedidoRepository.buscarParaReporte(any(Date.class), any(Date.class)))
                .thenReturn(Collections.emptyList());

        ReporteVentasDTO reporte = reporteService.ventasMensuales(anio, mes);

        ArgumentCaptor<Date> inicio = ArgumentCaptor.forClass(Date.class);
        ArgumentCaptor<Date> fin = ArgumentCaptor.forClass(Date.class);
        verify(pedidoRepository).buscarParaReporte(inicio.capture(), fin.capture());

        // Comparacion exacta (incluye milisegundos): el inicio debe ser 00:00:00.000 del dia 1
        assertThat(inicio.getValue()).isEqualTo(fecha(LocalDateTime.of(anio, mes, 1, 0, 0)));
        assertThat(fin.getValue()).isEqualTo(fecha(LocalDateTime.parse(finEsperado)));
        // El rango mostrado corresponde al consultado
        assertThat(reporte.getFechaInicio()).isEqualTo(fechaInicioMostrada);
        assertThat(reporte.getFechaFin()).isEqualTo(fechaFinMostrada);
    }

    @Test
    void ventasMensuales_sumaTotalesYFolios() {
        when(pedidoRepository.buscarParaReporte(any(Date.class), any(Date.class)))
                .thenReturn(List.of(pedido("PED-000003", 667.00), pedido("PED-000007", 5679.36)));

        ReporteVentasDTO reporte = reporteService.ventasMensuales(2026, 11);

        assertThat(reporte.getPeriodo()).isEqualTo("11/2026");
        assertThat(reporte.getNumeroPedidos()).isEqualTo(2);
        assertThat(reporte.getTotalVentas()).isCloseTo(6346.36, within(0.001));
        assertThat(reporte.getTicketPromedio()).isCloseTo(3173.18, within(0.001));
        assertThat(reporte.getFolios()).containsExactly("PED-000003", "PED-000007");
    }

    @Test
    void ventasMensuales_sinPedidos_totalesEnCero() {
        when(pedidoRepository.buscarParaReporte(any(Date.class), any(Date.class)))
                .thenReturn(Collections.emptyList());

        ReporteVentasDTO reporte = reporteService.ventasMensuales(2026, 11);

        assertThat(reporte.getNumeroPedidos()).isZero();
        assertThat(reporte.getTotalVentas()).isZero();
        assertThat(reporte.getTicketPromedio()).isZero();
        assertThat(reporte.getFolios()).isEmpty();
    }

    private static Date fecha(LocalDateTime fechaHora) {
        return Date.from(fechaHora.atZone(ZoneId.systemDefault()).toInstant());
    }

    private static Pedido pedido(String folio, double total) {
        Pedido p = new Pedido();
        p.setFolio(folio);
        p.setTotal(total);
        return p;
    }
}

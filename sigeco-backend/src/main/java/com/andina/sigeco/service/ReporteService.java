package com.andina.sigeco.service;

import com.andina.sigeco.dto.ReporteVentasDTO;
import com.andina.sigeco.model.Pedido;
import com.andina.sigeco.repository.PedidoRepository;
import com.andina.sigeco.util.FechaUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class ReporteService {

    private static final LocalTime ULTIMO_SEGUNDO_DEL_DIA = LocalTime.of(23, 59, 59);

    private final PedidoRepository pedidoRepository;

    public ReporteService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    /**
     * Reporte de ventas del mes. Lo usa Direccion Comercial para el cierre mensual.
     * RN-08: pedidos no cancelados del dia 1 a las 00:00:00 al ultimo dia a las 23:59:59, inclusive.
     * Se consulta como intervalo semiabierto [dia 1 00:00:00, dia 1 del mes siguiente 00:00:00)
     * para no perder pedidos del ultimo segundo del mes (SIG-5).
     */
    public ReporteVentasDTO ventasMensuales(int anio, int mes) {
        YearMonth periodo = YearMonth.of(anio, mes);
        Date inicio = aDate(periodo.atDay(1).atStartOfDay());
        Date inicioMesSiguiente = aDate(periodo.plusMonths(1).atDay(1).atStartOfDay());
        Date ultimoSegundo = aDate(periodo.atEndOfMonth().atTime(ULTIMO_SEGUNDO_DEL_DIA));

        List<Pedido> pedidos = pedidoRepository.buscarParaReporte(inicio, inicioMesSiguiente);

        ReporteVentasDTO dto = new ReporteVentasDTO();
        dto.setPeriodo(String.format("%02d/%d", mes, anio));
        dto.setFechaInicio(FechaUtil.formatearConHora(inicio));
        dto.setFechaFin(FechaUtil.formatearConHora(ultimoSegundo));
        dto.setNumeroPedidos(pedidos.size());

        double total = 0;
        for (Pedido p : pedidos) {
            total += p.getTotal();
            dto.getFolios().add(p.getFolio());
        }
        dto.setTotalVentas(total);
        dto.setTicketPromedio(pedidos.isEmpty() ? 0 : total / pedidos.size());
        return dto;
    }

    private static Date aDate(LocalDateTime fechaHora) {
        return Date.from(fechaHora.atZone(ZoneId.systemDefault()).toInstant());
    }
}

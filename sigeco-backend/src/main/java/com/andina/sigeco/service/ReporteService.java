package com.andina.sigeco.service;

import com.andina.sigeco.dto.ReporteVentasDTO;
import com.andina.sigeco.model.Pedido;
import com.andina.sigeco.repository.PedidoRepository;
import com.andina.sigeco.util.FechaUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class ReporteService {

    @Autowired
    private PedidoRepository pedidoRepository;

    /**
     * Reporte de ventas del mes. Lo usa Direccion Comercial para el cierre mensual.
     */
    public ReporteVentasDTO ventasMensuales(int anio, int mes) {
        Calendar cal = Calendar.getInstance();
        cal.set(anio, mes - 1, 1, 0, 0, 0);
        Date inicio = cal.getTime();

        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        Date fin = cal.getTime();

        List<Pedido> pedidos = pedidoRepository.buscarParaReporte(inicio, fin);

        ReporteVentasDTO dto = new ReporteVentasDTO();
        dto.setPeriodo(String.format("%02d/%d", mes, anio));
        dto.setFechaInicio(FechaUtil.formatear(inicio));
        dto.setFechaFin(FechaUtil.formatear(fin));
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
}

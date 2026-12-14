package com.andina.sigeco.controller;

import com.andina.sigeco.dto.ReporteVentasDTO;
import com.andina.sigeco.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @GetMapping("/ventas-mensuales")
    public ReporteVentasDTO ventasMensuales(@RequestParam int anio, @RequestParam int mes) {
        return reporteService.ventasMensuales(anio, mes);
    }
}

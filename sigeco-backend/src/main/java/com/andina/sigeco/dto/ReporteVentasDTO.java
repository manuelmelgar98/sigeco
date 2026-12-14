package com.andina.sigeco.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ReporteVentasDTO {

    private String periodo;
    private String fechaInicio;
    private String fechaFin;
    private Integer numeroPedidos;
    private Double totalVentas;
    private Double ticketPromedio;
    private List<String> folios = new ArrayList<>();
}

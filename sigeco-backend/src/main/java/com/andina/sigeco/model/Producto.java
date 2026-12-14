package com.andina.sigeco.model;

import lombok.Data;

import javax.persistence.*;

@Data
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String codigo;

    private String nombre;

    private String descripcion;

    private Double precio;

    private Integer stock;

    // TODO: usar para alertas de inventario (pendiente desde 2020)
    private Integer stockMinimo;

    // baja logica: activo = false
    private Boolean activo;
}

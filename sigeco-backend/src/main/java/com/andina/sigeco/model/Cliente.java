package com.andina.sigeco.model;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String rfc;

    private String email;

    private String telefono;

    // MENUDEO o MAYORISTA (se dejo como String porque el enum rompia la migracion de 2019)
    private String tipo;

    @Temporal(TemporalType.DATE)
    private Date fechaAlta;

    private Boolean activo;
}

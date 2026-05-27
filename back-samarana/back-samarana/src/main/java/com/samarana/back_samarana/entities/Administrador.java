package com.samarana.back_samarana.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "Administrador")
public class Administrador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_admin;

    private String usuario;
    private String contraseña;
    private String email;
}
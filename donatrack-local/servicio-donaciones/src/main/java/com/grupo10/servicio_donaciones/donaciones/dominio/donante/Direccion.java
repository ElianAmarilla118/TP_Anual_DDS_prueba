package com.grupo10.servicio_donaciones.donaciones.dominio.donante;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class Direccion {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "direccion_seq")
    @SequenceGenerator(name = "direccion_seq", sequenceName = "direccion_id_seq", allocationSize = 200)
    private Long id;
    private String calle;
    private Integer altura;
    private String localidad;
    private String codigoPostal;
}

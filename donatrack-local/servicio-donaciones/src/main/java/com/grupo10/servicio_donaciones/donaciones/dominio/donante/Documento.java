package com.grupo10.servicio_donaciones.donaciones.dominio.donante;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class Documento {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "documento_seq")
    @SequenceGenerator(name = "documento_seq", sequenceName = "documento_id_seq", allocationSize = 200)
    private Long id;
    private String tipoDocumento;
    private String documento;

}
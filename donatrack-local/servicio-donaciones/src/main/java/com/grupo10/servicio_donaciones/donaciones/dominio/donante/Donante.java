package com.grupo10.servicio_donaciones.donaciones.dominio.donante;

import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.Donacion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class Donante {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "donante_seq")
    @SequenceGenerator(name = "donante_seq", sequenceName = "donante_id_seq", allocationSize = 200)
    private Long id;
    @OneToMany(mappedBy = "donante", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Donacion> donaciones = new ArrayList<>();
    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE})
    @JoinColumn(name = "id_persona")
    private Persona persona;
    private String correoUsuario;
    @OneToMany(mappedBy = "donante", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE})
    private List<MedioContacto> mediosDeContacto = new ArrayList<>();
    private LocalDateTime ultimaInteraccion = LocalDateTime.now();


    public void desvincularRelaciones() {
        if (!donaciones.isEmpty()) donaciones.forEach(d -> d.setDonante(null));
        persona.desvincularRelaciones();
    }

    public void borrarDonaciones() {
        this.donaciones.clear();
    }

    public void setDonaciones(List<Donacion> donaciones) {
        this.donaciones = donaciones;
        setearDonaciones();
    }


    public void setMediosDeContacto(List<MedioContacto> mediosDeContacto) {
        this.mediosDeContacto = mediosDeContacto;
        setearMediosContactos();
    }

    public void agregarMedioContacto(MedioContacto contacto) {
        mediosDeContacto.add(contacto);
        contacto.setDonante(this);
    }

    public MedioContacto obtenerContactoPredeterminado() {
        return mediosDeContacto.stream().filter(p -> p.isEsPredeterminado()).findFirst().orElse(null);
    }


    public void setearDonaciones() {
        getDonaciones().forEach(d -> {
            d.setDonante(this);
        });
    }

    public void setearMediosContactos() {
        getMediosDeContacto().forEach(medioContacto -> {
            medioContacto.setDonante(this);
        });
    }


    public void eliminarDonacion(Long idDonacion) {
        donaciones.removeIf(d -> d.getId().equals(idDonacion));
    }

    public void agregarDonacion(Donacion donacion) {
        donaciones.add(donacion);
        donacion.setDonante(this);
    }

    public void cambiarContactoPredeterminado(MedioContacto contactoPredeterminado) {
        MedioContacto antiguo = this.obtenerContactoPredeterminado();
        if (antiguo != null) {
            antiguo.setEsPredeterminado(false);
        }
        if (!mediosDeContacto.contains(contactoPredeterminado)) {
            mediosDeContacto.add(contactoPredeterminado);
        }
        contactoPredeterminado.setEsPredeterminado(true);
    }

}
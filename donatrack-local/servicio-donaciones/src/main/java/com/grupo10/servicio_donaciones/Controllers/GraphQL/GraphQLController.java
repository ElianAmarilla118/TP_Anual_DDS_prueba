package com.grupo10.servicio_donaciones.Controllers.GraphQL;

import com.grupo10.servicio_donaciones.Services.GraphQLService.GraphQLService;
import com.grupo10.servicio_donaciones.donaciones.dominio.bien.Bien;
import com.grupo10.servicio_donaciones.donaciones.dominio.bien.BienPerecedero;
import com.grupo10.servicio_donaciones.donaciones.dominio.categoria.Categoria;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.Donacion;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.DonacionSegmentada;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.TipoEstadoDonacion;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.*;
import com.grupo10.servicio_donaciones.donaciones.dominio.entidad.EntidadBeneficiaria;
import com.grupo10.servicio_donaciones.donaciones.dominio.necesidad.Necesidad;
import com.grupo10.servicio_donaciones.donaciones.dominio.necesidad.NecesidadRecurrente;
import com.grupo10.servicio_donaciones.donaciones.dominio.necesidad.Periodo;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class GraphQLController {

    private final GraphQLService graphQLService;

    @QueryMapping
    public List<Donante> donantes(
            @Argument Long id,
            @Argument String documento,
            @Argument String nombreORazonSocial) {
        return graphQLService.obtenerDonantes(id, documento, nombreORazonSocial);
    }

    @QueryMapping
    public Donante donantePorId(@Argument Long id) {
        return graphQLService.obtenerDonantePorId(id);
    }

    @QueryMapping
    public List<Donacion> donaciones(
            @Argument Long idDonante,
            @Argument String categoriaNombre,
            @Argument String subcategoriaNombre,
            @Argument TipoEstadoDonacion estado) {
        return graphQLService.obtenerDonaciones(idDonante, categoriaNombre, subcategoriaNombre, estado);
    }

    @QueryMapping
    public List<DonacionSegmentada> donacionesSegmentadas(
            @Argument Long idDonante,
            @Argument String categoriaNombre,
            @Argument String subcategoriaNombre,
            @Argument TipoEstadoDonacion estado) {
        return graphQLService.obtenerDonacionesSegmentadas(idDonante, categoriaNombre, subcategoriaNombre, estado);
    }

    @QueryMapping
    public Donacion donacionPorId(@Argument Long id) {
        return graphQLService.obtenerDonacionPorId(id);
    }

    @QueryMapping
    public List<EntidadBeneficiaria> entidadesBeneficiarias(
            @Argument Long id,
            @Argument String razonSocial,
            @Argument String direccion) {
        return graphQLService.obtenerEntidades(id, razonSocial, direccion);
    }

    @QueryMapping
    public EntidadBeneficiaria entidadBeneficiariaPorId(@Argument Long id) {
        return graphQLService.obtenerEntidadPorId(id);
    }

    @QueryMapping
    public List<Necesidad> necesidades(
            @Argument Long idEntidad,
            @Argument String categoriaNombre,
            @Argument String subcategoriaNombre,
            @Argument Boolean estaSatisfecha) {
        return graphQLService.obtenerNecesidades(idEntidad, categoriaNombre, subcategoriaNombre, estaSatisfecha);
    }

    @QueryMapping
    public Necesidad necesidadPorId(@Argument Long id) {
        return graphQLService.obtenerNecesidadPorId(id);
    }

    @QueryMapping
    public List<Categoria> categorias() {
        return graphQLService.obtenerCategorias();
    }

    @SchemaMapping(typeName = "Persona")
    public String nombre(Persona persona) {
        return (persona instanceof PersonaHumana ph) ? ph.getNombre() : null;
    }

    @SchemaMapping(typeName = "Persona")
    public Integer edad(Persona persona) {
        return (persona instanceof PersonaHumana ph) ? ph.getEdad() : null;
    }

    @SchemaMapping(typeName = "Persona")
    public Genero genero(Persona persona) {
        return (persona instanceof PersonaHumana ph) ? ph.getGenero() : null;
    }

    @SchemaMapping(typeName = "Persona")
    public String razonSocial(Persona persona) {
        return (persona instanceof PersonaJuridica pj) ? pj.getRazonSocial() : null;
    }

    @SchemaMapping(typeName = "Persona")
    public TipoPersonaJuridica tipoJuridica(Persona persona) {
        return (persona instanceof PersonaJuridica pj) ? pj.getTipoJuridica() : null;
    }

    @SchemaMapping(typeName = "Persona")
    public String rubro(Persona persona) {
        return (persona instanceof PersonaJuridica pj) ? pj.getRubro() : null;
    }

    @SchemaMapping(typeName = "Bien")
    public String fechaVencimiento(Bien bien) {
        if (bien instanceof BienPerecedero bp && bp.getFechaVencimiento() != null) {
            return bp.getFechaVencimiento().toString();
        }
        return null;
    }

    @SchemaMapping(typeName = "Necesidad")
    public Periodo periodo(Necesidad necesidad) {
        return (necesidad instanceof NecesidadRecurrente nr) ? nr.getPeriodo() : null;
    }

    @SchemaMapping(typeName = "Necesidad")
    public Integer cantidadRecibidaEnPeriodo(Necesidad necesidad) {
        return (necesidad instanceof NecesidadRecurrente nr) ? nr.getCantidadRecibidaEnPeriodo() : null;
    }
}
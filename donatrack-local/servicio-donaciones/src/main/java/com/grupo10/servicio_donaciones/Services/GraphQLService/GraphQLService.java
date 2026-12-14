package com.grupo10.servicio_donaciones.Services.GraphQLService;

import com.grupo10.servicio_donaciones.donaciones.dominio.categoria.Categoria;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.Donacion;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.DonacionSegmentada;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.TipoEstadoDonacion;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.Donante;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.Persona;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.PersonaHumana;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.PersonaJuridica;
import com.grupo10.servicio_donaciones.donaciones.dominio.entidad.EntidadBeneficiaria;
import com.grupo10.servicio_donaciones.donaciones.dominio.necesidad.Necesidad;
import com.grupo10.servicio_donaciones.repositorios.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GraphQLService {


    private final RepoCategorias repoCategorias;
    private final RepoDonaciones repoDonaciones;
    private final RepoDonacionesAsignadas repoDonacionesAsignadas;
    private final RepoDonantes repoDonantes;
    private final RepoEntidades repoEntidades;

    public List<Donante> obtenerDonantes(Long id, String documento, String nombreORazonSocial) {
        if (id != null) {
            return repoDonantes.findByIdWithDonaciones(id)
                    .map(List::of)
                    .orElseGet(() -> repoDonantes.findById(id).map(List::of).orElse(List.of()));
        }

        return repoDonantes.findAll().stream()
                .filter(d -> documento == null || (d.getPersona() != null && d.getPersona().getDocumento() != null &&
                        d.getPersona().getDocumento().getDocumento() != null &&
                        d.getPersona().getDocumento().getDocumento().contains(documento)))
                .filter(d -> nombreORazonSocial == null || matchesNombreORazonSocial(d.getPersona(), nombreORazonSocial))
                .collect(Collectors.toList());
    }

    public Donante obtenerDonantePorId(Long id) {
        return repoDonantes.findByIdWithDonaciones(id)
                .orElseGet(() -> repoDonantes.findById(id).orElse(null));
    }


    public List<Donacion> obtenerDonaciones(Long idDonante, String categoriaNombre, String subcategoriaNombre, TipoEstadoDonacion estado) {
        List<Donacion> lista = (idDonante != null)
                ? repoDonaciones.findByDonanteId(idDonante)
                : repoDonaciones.findAll();

        return lista.stream()
                .filter(d -> idDonante == null || (d.getDonante() != null && d.getDonante().getId().equals(idDonante)))
                .collect(Collectors.toList());
    }

    public List<DonacionSegmentada> obtenerDonacionesSegmentadas(Long idDonante, String categoriaNombre, String subcategoriaNombre, TipoEstadoDonacion estado) {
        List<DonacionSegmentada> segmentadas;

        if (idDonante != null && estado != null) {
            segmentadas = repoDonaciones.getAllSegmentadasWithEstadoDonacionAndIdDonante(idDonante, estado);
        } else if (idDonante != null && subcategoriaNombre != null) {
            segmentadas = repoDonaciones.getAllSegmentadasWithSubcategoriaAndIdDonante(idDonante, subcategoriaNombre);
        } else if (idDonante != null) {
            segmentadas = repoDonaciones.getAllSegmentadasWithIdDonacionAndIdDonante(idDonante);
        } else if (estado != null) {
            segmentadas = repoDonaciones.obtenerDonacionesSegmentadasPorEstado(estado);
        } else {
            // Si no se pasaron filtros específicos, obtenemos todas desde las donaciones iniciales
            segmentadas = repoDonaciones.findAll().stream()
                    .flatMap(d -> d.getDonacionesSegmentadas().stream())
                    .collect(Collectors.toList());
        }

        // Filtros adicionales en memoria para cubrir cualquier combinación residual
        return segmentadas.stream()
                .filter(d -> categoriaNombre == null || (d.getSubcategoria() != null && d.getSubcategoria().getCategoria() != null &&
                        d.getSubcategoria().getCategoria().getNombre().equalsIgnoreCase(categoriaNombre)))
                .filter(d -> subcategoriaNombre == null || (d.getSubcategoria() != null &&
                        d.getSubcategoria().getNombre().equalsIgnoreCase(subcategoriaNombre)))
                .collect(Collectors.toList());
    }

    public Donacion obtenerDonacionPorId(Long id) {
        return repoDonaciones.findById(id).orElse(null);
    }

    public DonacionSegmentada obtenerDonacionSegmentadaPorId(Long idSegmentada) {
        return repoDonaciones.findByDonacionSegmentadaId(idSegmentada).orElse(null);
    }


    public List<EntidadBeneficiaria> obtenerEntidades(Long id, String razonSocial, String direccion) {
        if (id != null) {
            return repoEntidades.findById(id).map(List::of).orElse(List.of());
        }

        return repoEntidades.findAll().stream()
                .filter(e -> razonSocial == null || (e.getRazonSocial() != null &&
                        e.getRazonSocial().toLowerCase().contains(razonSocial.toLowerCase())))
                .filter(e -> direccion == null || (e.getDireccion() != null &&
                        e.getDireccion().toLowerCase().contains(direccion.toLowerCase())))
                .collect(Collectors.toList());
    }

    public EntidadBeneficiaria obtenerEntidadPorId(Long id) {
        return repoEntidades.findById(id).orElse(null);
    }


    public List<Necesidad> obtenerNecesidades(Long idEntidad, String categoriaNombre, String subcategoriaNombre, Boolean estaSatisfecha) {
        List<Necesidad> necesidades;

        if (idEntidad != null) {
            necesidades = repoEntidades.findNecesidades(idEntidad);
        } else {
            necesidades = repoEntidades.findAll().stream()
                    .flatMap(e -> e.getNecesidades().stream())
                    .collect(Collectors.toList());
        }

        return necesidades.stream()
                .filter(n -> categoriaNombre == null || (n.getSubcategoria() != null && n.getSubcategoria().getCategoria() != null &&
                        n.getSubcategoria().getCategoria().getNombre().equalsIgnoreCase(categoriaNombre)))
                .filter(n -> subcategoriaNombre == null || (n.getSubcategoria() != null &&
                        n.getSubcategoria().getNombre().equalsIgnoreCase(subcategoriaNombre)))
                .filter(n -> estaSatisfecha == null || n.getEstaSatisfechaConDonacion().equals(estaSatisfecha))
                .collect(Collectors.toList());
    }

    public Necesidad obtenerNecesidadPorId(Long id) {
        return repoEntidades.findNecesidadById(id).orElse(null);
    }

    public List<Categoria> obtenerCategorias() {
        return repoCategorias.findAll();
    }

    private boolean matchesNombreORazonSocial(Persona persona, String query) {
        if (persona == null || query == null) return false;
        if (persona instanceof PersonaHumana ph) {
            return ph.getNombre() != null && ph.getNombre().toLowerCase().contains(query.toLowerCase());
        } else if (persona instanceof PersonaJuridica pj) {
            return pj.getRazonSocial() != null && pj.getRazonSocial().toLowerCase().contains(query.toLowerCase());
        }
        return false;
    }
}
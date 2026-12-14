package com.grupo10.servicio_donaciones.Services.ServiceBeneficiarias;

import com.grupo10.servicio_donaciones.donaciones.dominio.categoria.Categoria;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.BienAsignado;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.DonacionAsignada;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.DonacionSegmentada;
import com.grupo10.servicio_donaciones.donaciones.dominio.entidad.EntidadBeneficiaria;
import com.grupo10.servicio_donaciones.donaciones.dominio.necesidad.Necesidad;
import com.grupo10.servicio_donaciones.repositorios.RepoCategorias;
import com.grupo10.servicio_donaciones.repositorios.RepoEntidades;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServicioBeneficiarias {
    private final RepoEntidades repoBeneficiarias;
    private final RepoCategorias repoCategorias;

    public List<EntidadBeneficiaria> getAllEntidades() {
        log.info("Conectando a la BD para obtener todas las entidades beneficiarias...");
        List<EntidadBeneficiaria> result = repoBeneficiarias.findAll();
        log.info("Entidades beneficiarias recuperadas exitosamente de la BD.");
        return result;
    }

    public EntidadBeneficiaria getEntidadByEmail(String email) {
        log.info("Conectando a la BD para buscar entidad beneficiaria por email: {}", email);
        EntidadBeneficiaria result = repoBeneficiarias.findByCorreoUsuarioIgnoreCase(email).orElse(null);
        log.info("Búsqueda de entidad beneficiaria por email finalizada en la BD.");
        return result;
    }

    public EntidadBeneficiaria getEntidadById(Long idEntidad) {
        log.info("Conectando a la BD para buscar entidad beneficiaria por ID: {}", idEntidad);
        EntidadBeneficiaria result = repoBeneficiarias.findById(idEntidad).orElse(null);
        log.info("Búsqueda de entidad beneficiaria por ID finalizada en la BD.");
        return result;
    }

    public void setearCategorias(EntidadBeneficiaria entidad) {
        if (entidad != null) {
            entidad.getNecesidades().forEach(n -> {
                log.info("Conectando a la BD para obtener referencia de categoría ID: {}", n.getSubcategoria().getCategoria().getId());
                Categoria categoria = repoCategorias.getReferenceById(n.getSubcategoria().getCategoria().getId());
                log.info("Referencia de categoría obtenida de la BD.");
                n.getSubcategoria().setCategoria(categoria);
            });
        }
    }

    @Transactional
    public void seSatisfaceLaNecesidad(Necesidad necesidadResuelta) {
        log.info("Conectando a la BD para buscar la necesidad ID: {}", necesidadResuelta.getId());
        Necesidad necesidad = repoBeneficiarias.findNecesidadById(necesidadResuelta.getId()).get();
        log.info("Necesidad encontrada en la BD. Marcando como satisfecha...");
        necesidad.setEstaSatisfechaConDonacion(true);
        necesidad.setSatisfechaEn(LocalDate.now());
        log.info("Estado de necesidad actualizado a satisfecha en BD.");
    }

    public Necesidad buscarNecesidadDeEntidad(Long idNecesidad) {
        log.info("Conectando a la BD para buscar necesidad con ID: {}", idNecesidad);
        Necesidad result = repoBeneficiarias.findNecesidadById(idNecesidad).orElse(null);
        log.info("Búsqueda de necesidad finalizada en la BD.");
        return result;
    }

    public List<DonacionAsignada> getDonacionesAsignadasByIdEntidad(Long idEntidad) {
        log.info("Conectando a la BD para obtener donaciones asignadas de la entidad ID: {}", idEntidad);
        List<DonacionAsignada> result = repoBeneficiarias.findDonacionesAsignadasByIdEntidad(idEntidad);
        log.info("Donaciones asignadas recuperadas de la BD.");
        return result;
    }

    @Transactional
    public EntidadBeneficiaria createEntidad(EntidadBeneficiaria entidad) {
        log.info("Conectando a la BD para guardar nueva entidad beneficiaria...");
        repoBeneficiarias.save(entidad);
        log.info("Entidad beneficiaria guardada en la BD con éxito.");
        return entidad;
    }

    @Transactional
    public EntidadBeneficiaria updateEntidad(Long idEntidad, EntidadBeneficiaria updatedEntidad) {
        log.info("Conectando a la BD para buscar entidad beneficiaria a actualizar ID: {}", idEntidad);
        EntidadBeneficiaria entidad = repoBeneficiarias.findById(idEntidad).orElse(null);
        log.info("Entidad beneficiaria encontrada en la BD. Actualizando datos...");
        entidad.setDireccion(updatedEntidad.getDireccion());
        entidad.setTelefono(updatedEntidad.getTelefono());
        entidad.setRazonSocial(updatedEntidad.getRazonSocial());
        entidad.setCorreoRepresentante(updatedEntidad.getCorreoRepresentante());
        setearCategorias(entidad);
        log.info("Entidad beneficiaria actualizada con éxito en la BD.");
        return entidad;
    }

    @Transactional
    public String deleteEntidad(Long idEntidad) {
        log.info("Conectando a la BD para eliminar entidad beneficiaria ID: {}", idEntidad);
        repoBeneficiarias.deleteById(idEntidad);
        log.info("Entidad beneficiaria eliminada de la BD exitosamente.");
        return "Entidad eliminada.";
    }

    @Transactional
    public void asignarDonacionANecesidad(Necesidad necesidad, DonacionSegmentada donacion) {
        Integer faltante = necesidad.getCantidadObjetivo() - necesidad.getCantidadRecibida();
        Integer cantidadPorEntregar = Math.min(donacion.getBien().getCantidadActual(), faltante);
        necesidad.recibirBienes(cantidadPorEntregar);
        donacion.restarBienesAsignados(cantidadPorEntregar);
        donacion.agregarCantidadDeBienDonado(new BienAsignado(cantidadPorEntregar, necesidad.getId(), donacion));
    }
}
package com.grupo10.servicio_donaciones.Services.ServiceNecesidades;

import com.grupo10.servicio_donaciones.Services.ServiceBeneficiarias.ServicioBeneficiarias;
import com.grupo10.servicio_donaciones.donaciones.dominio.entidad.EntidadBeneficiaria;
import com.grupo10.servicio_donaciones.donaciones.dominio.necesidad.Necesidad;
import com.grupo10.servicio_donaciones.repositorios.RepoEntidades;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServicioNecesidades {
    private final RepoEntidades repoEntidades;
    private final ServicioBeneficiarias servicioBeneficiarias;

    public List<Necesidad> getAllNecesidades(Long idEntidad) {
        log.info("Conectando a la BD para obtener necesidades de la entidad ID: {}", idEntidad);
        List<Necesidad> result = repoEntidades.findNecesidades(idEntidad);
        log.info("Necesidades recuperadas exitosamente de la BD para la entidad ID: {}", idEntidad);
        return result;
    }

    public Necesidad getNecesidadById(Long idNecesidad) {
        log.info("Conectando a la BD para buscar necesidad por ID: {}", idNecesidad);
        Necesidad result = repoEntidades.findNecesidadById(idNecesidad).orElse(null);
        log.info("Búsqueda de necesidad por ID finalizada en la BD.");
        return result;
    }

    @Transactional
    public Necesidad createNecesidad(Long idEntidad, Necesidad necesidad) {
        log.info("Iniciando proceso de creación de necesidad para la entidad ID: {}", idEntidad);
        EntidadBeneficiaria entidad = servicioBeneficiarias.getEntidadById(idEntidad);
        servicioBeneficiarias.setearCategorias(entidad);
        entidad.agregarNecesidadActual(necesidad);
        log.info("Necesidad asociada y creada exitosamente para la entidad ID: {}", idEntidad);
        return necesidad;
    }

    @Transactional
    public Necesidad updateNecesidad(Long idNecesidad, Necesidad updatedNecesidad) {
        log.info("Iniciando proceso de actualización de la necesidad ID: {}", idNecesidad);
        Necesidad necesidad = servicioBeneficiarias.buscarNecesidadDeEntidad(idNecesidad);
        EntidadBeneficiaria entidadBeneficiaria = servicioBeneficiarias.getEntidadById(necesidad.getEntidadBeneficiaria().getId());
        servicioBeneficiarias.setearCategorias(entidadBeneficiaria);
        necesidad.aplicarActualizacion(updatedNecesidad);
        log.info("Necesidad ID {} actualizada exitosamente.", idNecesidad);
        return necesidad;
    }

    @Transactional
    public String deleteNecesidad(Long idNecesidad) {
        log.info("Iniciando proceso de eliminación de la necesidad ID: {}", idNecesidad);
        Necesidad necesidad = this.servicioBeneficiarias.buscarNecesidadDeEntidad(idNecesidad);
        EntidadBeneficiaria entidad = necesidad.getEntidadBeneficiaria();
        entidad.eliminarNecesidadActual(necesidad.getId());
        log.info("Necesidad ID {} eliminada exitosamente.", idNecesidad);
        return "Necesidad borrada";
    }
}
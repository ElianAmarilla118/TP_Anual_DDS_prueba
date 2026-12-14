package com.grupo10.servicio_donaciones.Controllers.cBeneficiarias;

import com.grupo10.servicio_donaciones.Services.ServiceBeneficiarias.ServicioBeneficiarias;
import com.grupo10.servicio_donaciones.Services.ServiceDonacionAsignada.ServicioDonacionAsignada;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.DonacionAsignada;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.DonacionSegmentada;
import com.grupo10.servicio_donaciones.donaciones.dominio.entidad.EntidadBeneficiaria;
import com.grupo10.servicio_donaciones.dtos.request.EntidadBeneficiariaRequestDTO;
import com.grupo10.servicio_donaciones.excepciones.DonacionVencidaException;
import com.grupo10.servicio_donaciones.mapper.DTOSMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/entidadesBeneficiarias")
@RequiredArgsConstructor
public class CBeneficiarias {

    private final DTOSMapper mapper;
    private final ServicioBeneficiarias servicioBeneficiarias;
    private final ServicioDonacionAsignada servicioDonacionAsignada;

    public Map<String, Object> aDonacionAsignadaREST(DonacionAsignada donacionAsignada) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", donacionAsignada.getId());
        dto.put("id_necesidad", donacionAsignada.getNecesidadResuelta().getId());
        dto.put("id_segmentadas", donacionAsignada.getDonacionesSegmentadas().stream().map(DonacionSegmentada::getId).toList());
        dto.put("fecha", donacionAsignada.getFechaHora());
        dto.put("asignacionCompleta", donacionAsignada.getAsignacionCompleta());
        return dto;
    }

    public Map<String, Object> aDonacionSegmentadaFallidaREST(Long idSegmentada, String mensaje) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", idSegmentada);
        dto.put("Error: ", mensaje);
        return dto;
    }

    // READ - Obtener todas las Entidades Beneficiarias
    @GetMapping("")
    public ResponseEntity<?> getAllEntidades() {
        try {
            log.info("Iniciando obtención de todas las entidades beneficiarias...");
            var result = servicioBeneficiarias.getAllEntidades().stream()
                    .map(mapper::deDominioAResponse)
                    .toList();
            log.info("Entidades beneficiarias obtenidas con éxito.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener las entidades beneficiarias: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // READ - Obtener entidad por email
    @GetMapping("/email")
    public ResponseEntity<?> getPersonaByEmail(@RequestParam("email") String email) {
        try {
            log.info("Iniciando búsqueda de entidad por email: {}", email);
            var result = mapper.deDominioAResponse(servicioBeneficiarias.getEntidadByEmail(email));
            log.info("Entidad con email {} obtenido exitosamente.", email);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener entidad por email {}: {}", email, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // READ - Obtener una Entidad Beneficiaria por id
    @GetMapping("/{idEntidad}")
    public ResponseEntity<?> getEntidadById(@PathVariable Long idEntidad) {
        try {
            log.info("Iniciando búsqueda de entidad beneficiaria con ID: {}", idEntidad);
            var result = mapper.deDominioAResponse(servicioBeneficiarias.getEntidadById(idEntidad));
            log.info("Entidad beneficiaria con ID {} obtenida con éxito.", idEntidad);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener entidad beneficiaria ID {}: {}", idEntidad, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/{idEntidad}/donaciones-asignadas")
    public ResponseEntity<?> getDonacionesAsignadasByIdEntidad(@PathVariable Long idEntidad) {
        try {
            log.info("Iniciando consulta de donaciones asignadas para la entidad ID: {}", idEntidad);
            var result = servicioBeneficiarias.getDonacionesAsignadasByIdEntidad(idEntidad).stream().map(mapper::deDominioAResponse).collect(Collectors.toList());
            log.info("Donaciones asignadas para la entidad ID {} obtenidas con éxito.", idEntidad);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener donaciones asignadas para entidad ID {}: {}", idEntidad, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // CREATE - Agregar una nueva Entidad Beneficiaria
    @PostMapping("")
    public ResponseEntity<?> createEntidad(@RequestBody EntidadBeneficiariaRequestDTO dto) {
        try {
            log.info("Iniciando creación de nueva entidad beneficiaria...");
            EntidadBeneficiaria entidad = mapper.deDTORequestADominio(dto);
            EntidadBeneficiaria creada = servicioBeneficiarias.createEntidad(entidad);
            var result = mapper.deDominioAResponse(creada);
            log.info("Entidad beneficiaria creada exitosamente.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al crear entidad beneficiaria: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // UPDATE - Actualizar una Entidad Beneficiaria existente
    @PutMapping("/{idEntidad}")
    public ResponseEntity<?> updateEntidad(@PathVariable Long idEntidad, @RequestBody EntidadBeneficiariaRequestDTO dto) {
        try {
            log.info("Iniciando actualización de entidad beneficiaria con ID: {}", idEntidad);
            EntidadBeneficiaria entidad = mapper.deDTORequestADominio(dto);
            EntidadBeneficiaria actualizada = servicioBeneficiarias.updateEntidad(idEntidad, entidad);
            var result = mapper.deDominioAResponse(actualizada);
            log.info("Entidad beneficiaria con ID {} actualizada exitosamente.", idEntidad);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al actualizar entidad beneficiaria ID {}: {}", idEntidad, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // DELETE - Eliminar una Entidad Beneficiaria
    @DeleteMapping("/{idEntidad}")
    public ResponseEntity<?> deleteEntidad(@PathVariable Long idEntidad) {
        try {
            log.info("Iniciando eliminación de entidad beneficiaria con ID: {}", idEntidad);
            var result = servicioBeneficiarias.deleteEntidad(idEntidad);
            log.info("Entidad beneficiaria con ID {} eliminada exitosamente.", idEntidad);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al eliminar entidad beneficiaria ID {}: {}", idEntidad, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Asignar donación segmentada a la necesidad de la entidad
    @PostMapping("/{idEntidad}/necesidades/{idNecesidad}/donaciones/{idDonacion}")
    public ResponseEntity<?> asignarDonacionAEntidadPorNecesidad(
            @PathVariable Long idEntidad,
            @PathVariable Long idNecesidad,
            @PathVariable Long idDonacion) {
        try {
            log.info("Comenzando asignación de donación ID {} a entidad ID {} para la necesidad ID {}", idDonacion, idEntidad, idNecesidad);
            var result = aDonacionAsignadaREST(
                    servicioDonacionAsignada.asignarDonacionAEntidadConNecesidad(idDonacion, idEntidad, idNecesidad)
            );
            log.info("Donación asignada a la necesidad exitosamente.");
            return ResponseEntity.ok(result);
        } catch (DonacionVencidaException donacionVencidaException) {
            log.warn("Donación segmentada ID {} vencida al realizar a asignación: {}", idDonacion, donacionVencidaException.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(aDonacionSegmentadaFallidaREST(idDonacion, donacionVencidaException.getMessage()));
        } catch (Exception e) {
            log.error("Error al asignar donación ID {} a entidad ID {}: {}", idDonacion, idEntidad, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Agregar una donación segmentada a una asignación incompleta
    @PostMapping("/donacionesAsignadas/{idDonacionAsignada}/donaciones/{idDonacionSegmentada}")
    public ResponseEntity<?> agregarDonacionADonacionAsignadaIncompleta(
            @PathVariable Long idDonacionAsignada,
            @PathVariable Long idDonacionSegmentada) {
        try {
            log.info("Iniciando agregado de donación segmentada ID {} a la asignación incompleta ID {}", idDonacionSegmentada, idDonacionAsignada);
            var result = aDonacionAsignadaREST(
                    servicioDonacionAsignada.agregarDonacionADonacionAsignadaIncompleta(idDonacionAsignada, idDonacionSegmentada)
            );
            log.info("Donación segmentada agregada a la asignación incompleta exitosamente.");
            return ResponseEntity.ok(result);
        } catch (DonacionVencidaException donacionVencidaException) {
            log.warn("Donación segmentada ID {} vencida al agregar a asignación ID {}: {}", idDonacionSegmentada, idDonacionAsignada, donacionVencidaException.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(aDonacionSegmentadaFallidaREST(idDonacionSegmentada, donacionVencidaException.getMessage()));
        } catch (Exception e) {
            log.error("Error al agregar donación segmentada ID {} a asignación ID {}: {}", idDonacionSegmentada, idDonacionAsignada, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
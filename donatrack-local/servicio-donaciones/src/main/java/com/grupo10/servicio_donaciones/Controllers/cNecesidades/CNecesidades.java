package com.grupo10.servicio_donaciones.Controllers.cNecesidades;

import com.grupo10.servicio_donaciones.Services.ServiceNecesidades.ServicioNecesidades;
import com.grupo10.servicio_donaciones.donaciones.dominio.necesidad.Necesidad;
import com.grupo10.servicio_donaciones.dtos.request.NecesidadRequestDTO;
import com.grupo10.servicio_donaciones.mapper.DTOSMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/entidadesBeneficiarias/{idEntidad}/necesidades")
@RequiredArgsConstructor
public class CNecesidades {

    private final DTOSMapper mapper;
    private final ServicioNecesidades servicioNecesidades;

    // READ - Obtener todas las Necesidades
    @GetMapping("")
    public ResponseEntity<?> getAllNecesidades(@PathVariable Long idEntidad) {
        try {
            log.info("Iniciando consulta de todas las necesidades de la entidad ID: {}", idEntidad);
            var result = servicioNecesidades.getAllNecesidades(idEntidad).stream()
                    .map(mapper::deDominioAResponse)
                    .toList();
            log.info("Necesidades de la entidad ID {} obtenidas con éxito.", idEntidad);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener necesidades de la entidad ID {}: {}", idEntidad, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // READ - Obtener una Necesidad por ID
    @GetMapping("/{idNecesidad}")
    public ResponseEntity<?> getNecesidadById(
            @PathVariable Long idEntidad,
            @PathVariable Long idNecesidad) {
        try {
            log.info("Iniciando búsqueda de necesidad ID {} para la entidad ID: {}", idNecesidad, idEntidad);
            var result = mapper.deDominioAResponse(servicioNecesidades.getNecesidadById(idNecesidad));
            log.info("Necesidad ID {} obtenida con éxito.", idNecesidad);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener necesidad ID {}: {}", idNecesidad, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // CREATE - Agregar una nueva Necesidad
    @PostMapping("")
    public ResponseEntity<?> createNecesidad(
            @PathVariable Long idEntidad,
            @RequestBody NecesidadRequestDTO dto) {
        try {
            log.info("Iniciando creación de nueva necesidad para la entidad ID: {}", idEntidad);
            Necesidad necesidad = mapper.deDTORequestADominio(dto);
            Necesidad creada = servicioNecesidades.createNecesidad(idEntidad, necesidad);
            var result = mapper.deDominioAResponse(creada);
            log.info("Nueva necesidad creada exitosamente para la entidad ID: {}", idEntidad);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al crear necesidad para la entidad ID {}: {}", idEntidad, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // UPDATE - Actualizar una Necesidad existente de una entidad
    @PutMapping("/{idNecesidad}")
    public ResponseEntity<?> updateNecesidad(
            @PathVariable Long idEntidad,
            @PathVariable Long idNecesidad,
            @RequestBody NecesidadRequestDTO dto) {
        try {
            log.info("Iniciando actualización de la necesidad ID {} para la entidad ID: {}", idNecesidad, idEntidad);
            Necesidad necesidad = mapper.deDTORequestADominio(dto);
            Necesidad actualizada = servicioNecesidades.updateNecesidad(idNecesidad, necesidad);
            var result = mapper.deDominioAResponse(actualizada);
            log.info("Necesidad ID {} actualizada exitosamente.", idNecesidad);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al actualizar necesidad ID {}: {}", idNecesidad, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // DELETE - Eliminar una Necesidad
    @DeleteMapping("/{idNecesidad}")
    public ResponseEntity<?> deleteNecesidad(
            @PathVariable Long idEntidad,
            @PathVariable Long idNecesidad) {
        try {
            log.info("Iniciando eliminación de la necesidad ID {} de la entidad ID: {}", idNecesidad, idEntidad);
            var result = servicioNecesidades.deleteNecesidad(idNecesidad);
            log.info("Necesidad ID {} eliminada exitosamente.", idNecesidad);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al eliminar necesidad ID {}: {}", idNecesidad, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
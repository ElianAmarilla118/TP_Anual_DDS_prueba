package com.grupo10.servicio_donaciones.Controllers.cDonaciones;

import com.grupo10.servicio_donaciones.Services.ServiceDonaciones.ServicioDonacion;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.Donacion;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.TipoEstadoDonacion;
import com.grupo10.servicio_donaciones.dtos.request.DonacionRequestDTO;
import com.grupo10.servicio_donaciones.dtos.request.EstadoDonacionRequestDTO;
import com.grupo10.servicio_donaciones.mapper.DTOSMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/donantes/{idDonante}/donaciones")
@RequiredArgsConstructor
public class CDonacion {

    private final DTOSMapper mapper;
    private final ServicioDonacion servicioDonacion;

    // Obtener todas las Donaciones
    @GetMapping("")
    public ResponseEntity<?> getAllDonaciones(@PathVariable Long idDonante) {
        try {
            log.info("Iniciando obtención de todas las donaciones para el donante ID: {}", idDonante);
            var result = servicioDonacion.getAllDonaciones(idDonante).stream()
                    .map(mapper::deDominioAResponse)
                    .toList();
            log.info("Donaciones obtenidas con éxito para el donante ID: {}", idDonante);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener donaciones del donante ID {}: {}", idDonante, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Obtener una Donacion por idDonacion
    @GetMapping("/{idDonacion}")
    public ResponseEntity<?> getDonacionById(@PathVariable Long idDonacion) {
        try {
            log.info("Iniciando búsqueda de donación con ID: {}", idDonacion);
            var result = mapper.deDominioAResponse(servicioDonacion.getDonacionById(idDonacion));
            log.info("Donación con ID {} obtenida con éxito.", idDonacion);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener donación ID {}: {}", idDonacion, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Obtener todas las donaciones segmentadas
    @GetMapping("/segmentadas")
    public ResponseEntity<?> obtenerDonacionesSegmentadasPorIdDonante(
            @PathVariable Long idDonante) {
        try {
            log.info("Iniciando consulta de donaciones segmentadas para el donante ID: {}", idDonante);
            var result = servicioDonacion.obtenerDonacionesSegmentadas(idDonante).stream().map(mapper::deDominioAResponse).collect(Collectors.toList());
            log.info("Donaciones segmentadas obtenidas con éxito para el donante ID: {}", idDonante);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener donaciones segmentadas para donante ID {}: {}", idDonante, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Obtener todas las donaciones segmentadas por estado
    @GetMapping("/{idDonacion}/segmentadas/estado")
    public ResponseEntity<?> obtenerDonacionesSegmentadasPorEstado(
            @PathVariable Long idDonante,
            @RequestParam(value = "estadoDonacion") TipoEstadoDonacion estadoDonacion) {
        try {
            log.info("Iniciando consulta de donaciones segmentadas por estado {} para donante ID: {}", estadoDonacion, idDonante);
            var result = servicioDonacion.obtenerDonacionesSegmentadasPorEstado(idDonante, estadoDonacion);
            log.info("Donaciones segmentadas por estado obtenidas con éxito.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener donaciones segmentadas por estado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Obtener todas las donaciones segmentadas por subcategoria
    @GetMapping("/{idDonacion}/segmentadas/subcategoria")
    public ResponseEntity<?> obtenerDonacionesSegmentadasPorSubcategoria(
            @PathVariable Long idDonante,
            @RequestParam(value = "subcategoria") String subcategoria) {
        try {
            log.info("Iniciando consulta de donaciones segmentadas por subcategoría '{}' para donante ID: {}", subcategoria, idDonante);
            var result = servicioDonacion.obtenerDonacionesSegmentadasPorSubcategoria(idDonante, subcategoria);
            log.info("Donaciones segmentadas por subcategoría obtenidas con éxito.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener donaciones segmentadas por subcategoría: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Obtener todas las donaciones segmentadas por categoria
    @GetMapping("/{idDonacion}/segmentadas/categoria")
    public ResponseEntity<?> obtenerDonacionesSegmentadasPorCategoria(
            @PathVariable Long idDonante,
            @PathVariable Long idCategoria) {
        try {
            log.info("Iniciando consulta de donaciones segmentadas por categoría ID {} para donante ID: {}", idCategoria, idDonante);
            var result = servicioDonacion.obtenerDonacionesSegmentadasPorCategoria(idDonante, idCategoria);
            log.info("Donaciones segmentadas por categoría obtenidas con éxito.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener donaciones segmentadas por categoría: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Obtener una donacion segmentada especifica
    @GetMapping("/{idDonacion}/segmentadas/{idSegmentada}")
    public ResponseEntity<?> obtenerDonacionSegmentada(
            @PathVariable Long idDonante,
            @PathVariable Long idDonacion,
            @PathVariable Long idSegmentada) {
        try {
            log.info("Iniciando búsqueda de donación segmentada ID {} para donante ID: {}", idSegmentada, idDonante);
            var result = servicioDonacion.obtenerDonacionSegmentada(idSegmentada);
            log.info("Donación segmentada ID {} obtenida con éxito.", idSegmentada);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener donación segmentada ID {}: {}", idSegmentada, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Agregar una nueva Donacion
    @PostMapping("")
    public ResponseEntity<?> createDonacion(
            @RequestBody DonacionRequestDTO dto,
            @PathVariable Long idDonante) {
        try {
            log.info("Iniciando creación de nueva donación para el donante ID: {}", idDonante);
            Donacion donacion = mapper.deDTORequestADominio(dto);
            Donacion creada = servicioDonacion.createDonacion(donacion, idDonante);
            var result = mapper.deDominioAResponse(creada);
            log.info("Donación creada exitosamente para el donante ID: {}", idDonante);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al crear donación para el donante ID {}: {}", idDonante, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Actualizar una Donacion existente
    @PutMapping("/{idDonacion}")
    public ResponseEntity<?> updateDonacion(
            @RequestBody DonacionRequestDTO dto,
            @PathVariable Long idDonacion) {
        try {
            log.info("Iniciando actualización de la donación ID: {}", idDonacion);
            Donacion donacion = mapper.deDTORequestADominio(dto);
            Donacion actualizada = servicioDonacion.updateDonacion(idDonacion, donacion);
            var result = mapper.deDominioAResponse(actualizada);
            log.info("Donación ID {} actualizada exitosamente.", idDonacion);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al actualizar donación ID {}: {}", idDonacion, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Eliminar una Donacion
    @DeleteMapping("/{idDonacion}")
    public ResponseEntity<?> deleteDonacion(
            @PathVariable Long idDonante,
            @PathVariable Long idDonacion) {
        try {
            log.info("Iniciando eliminación de la donación ID: {} para el donante ID: {}", idDonacion, idDonante);
            var result = servicioDonacion.deleteDonacion(idDonacion);
            log.info("Donación ID {} eliminada exitosamente.", idDonacion);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al eliminar donación ID {}: {}", idDonacion, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Indicar que una Donacion esta vencida
    @PatchMapping("/{idDonacion}/segmentadas/{idSegmentada}")
    public ResponseEntity<?> actualizarEstadoDonacionAVencida(
            @PathVariable Long idDonacion,
            @PathVariable Long idSegmentada,
            @RequestBody EstadoDonacionRequestDTO dto) {
        try {
            log.info("Iniciando actualización a vencida de la donación segmentada ID {} (donación ID {})", idSegmentada, idDonacion);
            var result = servicioDonacion.actualizarDonacionAVencida(idDonacion, idSegmentada, mapper.deDTORequestADominio(dto));
            log.info("Donación segmentada ID {} marcada como vencida exitosamente.", idSegmentada);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al actualizar donación segmentada ID {} a vencida: {}", idSegmentada, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
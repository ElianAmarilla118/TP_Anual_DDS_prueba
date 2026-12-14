package com.grupo10.servicio_donaciones.Controllers.cRankingsEntidades;

import com.grupo10.servicio_donaciones.Services.ServiceAsignacion.ServicioAsignacion;
import com.grupo10.servicio_donaciones.mapper.DTOSMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rankings")
public class CRankingsEntidades {
    private final ServicioAsignacion servicioAsignacion;
    private final DTOSMapper mapper;

    @GetMapping("")
    public ResponseEntity<?> obtenerRankings() {
        try {
            log.info("Iniciando consulta de rankings de entidades beneficiarias...");
            var result = servicioAsignacion.obtenerRankings().stream().map(mapper::deDominioAResponse).collect(Collectors.toList());
            log.info("Rankings obtenidos con éxito.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener los rankings: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/{idDonacion}")
    public ResponseEntity<?> obtenerEntidadesRepetidas(@PathVariable Long idDonacion) {
        try {
            log.info("Iniciando filtrado de entidades repetidas para la donación ID: {}", idDonacion);
            var result = servicioAsignacion.filtrarEntidades(idDonacion).stream().map(mapper::deDominioAResponse).collect(Collectors.toList());
            log.info("Entidades repetidas filtradas con éxito para la donación ID: {}", idDonacion);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al filtrar entidades para donación ID {}: {}", idDonacion, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping("")
    public ResponseEntity<?> crearRankings() {
        try {
            log.info("Iniciando generación de nuevos rankings de entidades...");
            var result = servicioAsignacion.generarRanking();
            log.info("Rankings de entidades generados con éxito.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al generar los rankings: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
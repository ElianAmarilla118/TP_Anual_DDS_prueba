package com.grupo10.servicio_donaciones.Controllers.cDonaciones;

import com.grupo10.servicio_donaciones.Services.ServiceDonaciones.ServicioDonacion;
import com.grupo10.servicio_donaciones.mapper.DTOSMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/donaciones-asignadas")
@RequiredArgsConstructor
public class CDonacionAsignada {

    private final ServicioDonacion servicioDonacion;
    private final DTOSMapper mapper;

    // Conocer las donaciones ya asignadas
    @GetMapping("")
    public ResponseEntity<?> obtenerDonacionesAsignadas() {
        try {
            log.info("Iniciando consulta de todas las donaciones asignadas...");
            var result = servicioDonacion.obtenerDonacionesAsignadas().stream().map(mapper::deDominioAResponse).collect(Collectors.toList());
            log.info("Donaciones asignadas obtenidas con éxito.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener donaciones asignadas: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
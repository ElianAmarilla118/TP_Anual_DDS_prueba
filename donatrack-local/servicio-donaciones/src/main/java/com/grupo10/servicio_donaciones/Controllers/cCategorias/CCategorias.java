package com.grupo10.servicio_donaciones.Controllers.cCategorias;

import com.grupo10.servicio_donaciones.repositorios.RepoCategorias;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CCategorias {

    private final RepoCategorias repoCategorias;

    @GetMapping("")
    public ResponseEntity<?> getAllEntidades() {
        try {
            log.info("Iniciando obtención de todas las categorías...");
            var result = repoCategorias.findAll().stream().toList();
            log.info("Categorías obtenidas con éxito.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener las categorías: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
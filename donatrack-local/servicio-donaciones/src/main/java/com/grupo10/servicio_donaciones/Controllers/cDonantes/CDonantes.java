package com.grupo10.servicio_donaciones.Controllers.cDonantes;

import com.grupo10.servicio_donaciones.Services.ServiceDonantes.ServicioDonantes;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.Donante;
import com.grupo10.servicio_donaciones.dtos.request.DonanteRequestDTO;
import com.grupo10.servicio_donaciones.mapper.DTOSMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/donantes")
@RequiredArgsConstructor
public class CDonantes {

    private final DTOSMapper mapper;
    private final ServicioDonantes servicioDonantes;

    // READ - Obtener todos los Donantes
    @GetMapping("")
    public ResponseEntity<?> getAllPersonas(
            @RequestParam(value = "tipoD", required = false) String tipoD,
            @RequestParam(value = "doc", required = false) String doc) {
        try {
            log.info("Iniciando obtención de donantes...");
            if (tipoD != null && doc != null) {
                log.info("Buscando donante por tipo de doc '{}' y número '{}'", tipoD, doc);
                var result = List.of(mapper.deDominioAResponse(servicioDonantes.obtenerPersonaPorDocumento(tipoD, doc)));
                log.info("Donante encontrado por documento exitosamente.");
                return ResponseEntity.ok(result);
            }
            var result = servicioDonantes.getAllPersonas().stream()
                    .map(mapper::deDominioAResponse)
                    .toList();
            log.info("Lista completa de donantes obtenida con éxito.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener los donantes: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // READ - Obtener Donante por email
    @GetMapping("/email")
    public ResponseEntity<?> getPersonaByEmail(@RequestParam("email") String email) {
        try {
            log.info("Iniciando búsqueda de donante por email: {}", email);
            var result = mapper.deDominioAResponse(servicioDonantes.obtenerPorEmail(email));
            log.info("Donante con email {} obtenido exitosamente.", email);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener donante por email {}: {}", email, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // READ - Obtener Donante por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getPersonaById(@PathVariable Long id) {
        try {
            log.info("Iniciando búsqueda de donante por ID: {}", id);
            var result = mapper.deDominioAResponse(servicioDonantes.obtenerPorId(id));
            log.info("Donante con ID {} obtenido exitosamente.", id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al obtener donante con ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // CREATE - Agregar un nuevo donante
    @PostMapping("")
    public ResponseEntity<?> createPersona(@RequestBody DonanteRequestDTO dto) {
        try {
            log.info("Iniciando creación de un nuevo donante...");
            Donante donante = mapper.deDTORequestADominio(dto);
            Donante creado = servicioDonantes.createPersona(donante);
            var result = mapper.deDominioAResponse(creado);
            log.info("Nuevo donante creado exitosamente.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al crear donante: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    //Alta por el admin
    @PostMapping("/admin")
    public ResponseEntity<?> createPersonaByAdmin(
            @RequestBody DonanteRequestDTO dto,
            @RequestParam("email") String email) {
        try {
            log.info("Iniciando alta de donante por administrador con email: {}", email);
            Donante donante = mapper.deDTORequestADominio(dto);
            Donante creado = servicioDonantes.createPersona(donante);
            servicioDonantes.crearUsuarioKeycloak(creado, email, null);
            var result = mapper.deDominioAResponse(creado);
            log.info("Donante y usuario de Keycloak creados por administrador exitosamente.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error en alta de donante por administrador: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Importar CSV
    @PostMapping("/importador")
    public ResponseEntity<?> importarCSV(@RequestParam("archivo") MultipartFile archivo) {
        try {

            if (archivo.isEmpty()) {
                log.warn("El archivo CSV subido está vacío.");
                return ResponseEntity.badRequest().body("El archivo está vacío.");
            }
            List<Donante> donantesDelCsv = servicioDonantes.iniciarImportacionCSV(archivo);
            servicioDonantes.importarCSV(donantesDelCsv);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error durante la importación CSV: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // UPDATE - Actualizar donante existente
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDonante(@PathVariable Long id, @RequestBody DonanteRequestDTO dto) {
        try {
            log.info("Iniciando actualización del donante ID: {}", id);
            Donante donante = mapper.deDTORequestADominio(dto);
            Donante actualizado = servicioDonantes.updateDonante(id, donante);
            var result = mapper.deDominioAResponse(actualizado);
            log.info("Donante ID {} actualizado exitosamente.", id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al actualizar donante ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // DELETE - Eliminar un donante
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePersona(@PathVariable Long id) {
        try {
            log.info("Iniciando eliminación del donante ID: {}", id);
            var result = servicioDonantes.deletePersona(id);
            log.info("Donante ID {} eliminado exitosamente.", id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al eliminar donante ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
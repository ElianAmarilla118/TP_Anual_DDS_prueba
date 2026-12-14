package org.example.coladenotificaciones.Controllers;

import lombok.extern.slf4j.Slf4j;
import org.example.coladenotificaciones.Services.MensajesService;
import org.example.coladenotificaciones.domain.NotificacionRequestDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/mensajes")
public class MensajesController {
    @Value("${INTERNAL_SECRET_IN}")
    private String internalSecret;

    private final MensajesService mensajesService;
    public MensajesController(MensajesService mensajesService) {
        this.mensajesService = mensajesService;
    }

    @PostMapping("")
    public ResponseEntity<?> capturarMensaje(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Internal-Secret", required = false) String secret,
            @RequestBody NotificacionRequestDTO mensaje){

        boolean esUsuarioAutenticado = authHeader != null && authHeader.startsWith("Bearer ");
        boolean esColaInternaValida = internalSecret.equals(secret);

        if (!esUsuarioAutenticado && !esColaInternaValida) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Acceso no autorizado");
        }

        log.info("Se recibio el siguiente mensaje para ser notificado '{}'", mensaje);
        mensajesService.guardarMensaje(mensaje);
        mensajesService.enviarMensajes();
        var result = ResponseEntity.ok().build();
        log.info("Se ha realizado el procesamiento interno de la notificaicón");
        return result;
    }


}

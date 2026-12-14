package com.grupo10.servicio_donaciones.Controllers.cNotificaciones;

import com.grupo10.servicio_donaciones.Services.ServiceDonacionAsignada.ServicioDonacionAsignada;
import com.grupo10.servicio_donaciones.donaciones.mensajes.MensajeConfirmacionEntrega;
import com.grupo10.servicio_donaciones.donaciones.mensajes.MensajeEntregaFallida;
import com.grupo10.servicio_donaciones.donaciones.mensajes.MensajeInicioDeRuta;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/notificaciones")
public class CNotificaciones {
    private final ServicioDonacionAsignada servicioDonacionAsignada;

    public CNotificaciones(ServicioDonacionAsignada servicioDonacionAsignada) {
        this.servicioDonacionAsignada = servicioDonacionAsignada;
    }

    @PostMapping("/iniciosDeRutas")
    public ResponseEntity<?> comenzarRuta(@RequestBody MensajeInicioDeRuta mensajeInicioDeRuta) {
        try {
            log.info("Iniciando procesamiento de inicio de ruta para asignación ID: {}", mensajeInicioDeRuta.getIdAsignada());
            var result = servicioDonacionAsignada.comenzarRuta(mensajeInicioDeRuta);
            log.info("Inicio de ruta procesado exitosamente.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al procesar inicio de ruta para asignación ID {}: {}", mensajeInicioDeRuta.getIdAsignada(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping("/entregasConfirmadas")
    public ResponseEntity<?> updateEstadoDonacion(@RequestBody MensajeConfirmacionEntrega mensajeConfirmacionEntrega) {
        try {
            log.info("Iniciando procesamiento de confirmación de entrega para asignación ID: {}", mensajeConfirmacionEntrega.getIdAsignada());
            var result = servicioDonacionAsignada.entregaConfirmada(mensajeConfirmacionEntrega);
            log.info("Confirmación de entrega procesada exitosamente.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al confirmar entrega para asignación ID {}: {}", mensajeConfirmacionEntrega.getIdAsignada(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping("/entregasFallidas")
    public ResponseEntity<?> updateEstadoDonacion(@RequestBody MensajeEntregaFallida mensajeEntregaFallida) {
        try {
            log.info("Iniciando procesamiento de entrega fallida para asignación ID: {}", mensajeEntregaFallida.getIdAsignada());
            var result = servicioDonacionAsignada.entregaFallida(mensajeEntregaFallida);
            log.info("Entrega fallida procesada exitosamente.");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error al procesar entrega fallida para asignación ID {}: {}", mensajeEntregaFallida.getIdAsignada(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
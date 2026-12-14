package org.example.broker.brokerController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.broker.comunicador.Comunicador;
import org.example.broker.dominio.donacion.*;
import org.example.broker.dominio.mensajes.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BrokerController {
    private final Comunicador comunicador;
    @PostMapping("/donacionesAsignadas")
    public ResponseEntity<?> enviarDonacionAsignada(@RequestBody DonacionAsignadaDTO donacionAsignada) {
        log.info("Se ha realizado una asignación de una donacion a una entidad: '{}'", donacionAsignada);
        comunicador.enviarDonacionAsignada(donacionAsignada);
        var result = ResponseEntity.ok().build();
        log.info("Aviso realizado a logistica de donacion asignada");
        return result;
    }

    // #-- Recibir de logistica --#
    @PostMapping("/iniciosDeRutas")
    public ResponseEntity<?> comenzarRuta(@RequestBody MensajeInicioDeRuta mensajeInicioDeRuta) {
        log.info("Se recibio el siguiente inicio de ruta: '{}'", mensajeInicioDeRuta);
        comunicador.enviarInicioDeRuta(mensajeInicioDeRuta);
        var result = ResponseEntity.ok("OK");
        log.info("Aviso realizado a donaciones sobre inicio de ruta");
        return result;
    }

    @PostMapping("/entregasConfirmadas")
    public ResponseEntity<?> avisarEntregaRealizada(@RequestBody MensajeConfirmacionEntrega mensajeConfirmacionEntrega) {
        log.info("Se ha confirmado una entrega: '{}'", mensajeConfirmacionEntrega);
        comunicador.enviarEntregaRealizada(mensajeConfirmacionEntrega);
        comunicador.comunicarEntregaIncentivos(new MensajeConfirmacionIncentivosDTO(
                mensajeConfirmacionEntrega.getIdAsignada(),
                mensajeConfirmacionEntrega.getIdEntidad(),
                mensajeConfirmacionEntrega.getIdSegmentadasIncluidos().stream().toList()
        ));
        var result = ResponseEntity.ok("OK");
        log.info("Aviso realizado a donaciones sobre confirmación de entrega");
        return result;
    }

    @PostMapping("/entregasFallidas")
    public ResponseEntity<?> avisarEntregaFallida(@RequestBody MensajeEntregaFallida mensajeEntregaFallida) {
        log.info("Se recibio el siguiente mensaje de entrega fallida: '{}'", mensajeEntregaFallida);
        comunicador.enviarEntregaFallida(mensajeEntregaFallida);
        var result = ResponseEntity.ok("OK");
        log.info("Aviso de entrega fallida a donaciones realizado '{}'", mensajeEntregaFallida);
        return result;
    }

}

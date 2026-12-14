package org.example.coladenotificaciones.Services;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.example.coladenotificaciones.Repository.ColaDeMensajes;
import org.example.coladenotificaciones.domain.NotificacionRequestDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
@RequiredArgsConstructor
@Getter
@Setter
public class MensajesService {
    private final ColaDeMensajes cola_de_mensajes;
    @Qualifier("restClientNotificaciones")
    private final RestClient restClientNotificaciones;

    public Integer guardarMensaje(NotificacionRequestDTO mensaje){
        log.info("Guardando notificación");
        cola_de_mensajes.agregarMensaje(mensaje);
        return 200;
    }

    public NotificacionRequestDTO obtenerPrimerMensaje(){
        return cola_de_mensajes.obtenerUltimoMensajeSinEliminarlo();
    }

    @Scheduled(fixedDelay = 30000) //30 segundos
    public void reintentarMensajes() {
        enviarMensajes();
    }



    public void enviarMensajes(){
        while (cola_de_mensajes.listarCantidadMensajes() > 0) {
            NotificacionRequestDTO mensajePorEnviar = cola_de_mensajes.eliminarMensajeDeLaCola();
            try {
                restClientNotificaciones
                        .post()
                        .uri("/api/notificaciones")
                        .body(mensajePorEnviar)
                        .retrieve()
                        .toBodilessEntity();
                log.info("Mensaje enviado exitosamente");
            } catch (org.springframework.web.client.RestClientResponseException ex) {
                log.error("Error HTTP al notificar. Status: {}, Respuesta: {}",
                        ex.getStatusCode(), ex.getResponseBodyAsString(), ex);
                guardarMensaje(mensajePorEnviar);
                break;
            } catch (Exception ex) {
                log.error("Error al enviar notificación a través del RestClient: {}", ex.getMessage(), ex);
                guardarMensaje(mensajePorEnviar);
                break;
            }
        }
    }
}

package com.grupo10.servicio_donaciones.Services.ServiceDonacionAsignada;

import com.grupo10.servicio_donaciones.Services.ServiceBeneficiarias.ServicioBeneficiarias;
import com.grupo10.servicio_donaciones.Services.ServiceDonaciones.ServicioDonacion;
import com.grupo10.servicio_donaciones.Services.ServiceDonantes.ServicioDonantes;
import com.grupo10.servicio_donaciones.comunicador.Comunicador;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.*;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.Donante;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.MedioNotificacion;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.PersonaHumana;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.PersonaJuridica;
import com.grupo10.servicio_donaciones.donaciones.dominio.entidad.EntidadBeneficiaria;
import com.grupo10.servicio_donaciones.donaciones.dominio.necesidad.Necesidad;
import com.grupo10.servicio_donaciones.donaciones.mensajes.MensajeConfirmacionEntrega;
import com.grupo10.servicio_donaciones.donaciones.mensajes.MensajeEntregaFallida;
import com.grupo10.servicio_donaciones.donaciones.mensajes.MensajeInicioDeRuta;
import com.grupo10.servicio_donaciones.donaciones.mensajes.TipoEvento;
import com.grupo10.servicio_donaciones.excepciones.DonacionVencidaException;
import com.grupo10.servicio_donaciones.repositorios.RepoDonacionesAsignadas;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;

@Slf4j
@Service
//@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServicioDonacionAsignada {
    private final ServicioDonantes servicioDonantes;
    private final ServicioDonacion servicioDonacion;
    private final ServicioBeneficiarias servicioBeneficiarias;
    private final RepoDonacionesAsignadas repoDonacionesAsignadas;
    //@Qualifier("restClientMensajes")
    private final RestClient restClientMensajes;
    //@Qualifier("restClientBrokerLogistica")
    private final RestClient restClientBrokerLogistica;
    private final Comunicador comunicador;
    @Value("${diasTolerablesDeVencimiento}")
    private Integer diasTolerablesDeVencimiento;

    public void notificarMensajes(List<Long> donantesID, Long idEntidad, TipoEvento tipoEvento) {
        donantesID.forEach(id -> {
            Donante donante = servicioDonantes.obtenerPorId(id);
            String nombre = (donante.getPersona() instanceof PersonaHumana ph)
                    ? ph.getNombre()
                    : ((PersonaJuridica) donante.getPersona()).getRazonSocial();
            comunicador.comunicarMensaje(
                    nombre,
                    donante.obtenerContactoPredeterminado().getCorreoElectronico(),
                    donante.obtenerContactoPredeterminado().getTelefono(),
                    donante.obtenerContactoPredeterminado().getTipo(),
                    tipoEvento, restClientMensajes);
        });

        EntidadBeneficiaria entidad = servicioBeneficiarias.getEntidadById(idEntidad);
        comunicador.comunicarMensaje(entidad.getRazonSocial(),
                entidad.getCorreoRepresentante(),
                entidad.getTelefono(),
                MedioNotificacion.EMAIL,
                tipoEvento, restClientMensajes);
    }

    @Transactional
    public String comenzarRuta(MensajeInicioDeRuta mensajeInicioDeRuta) {
        log.info("Conectando a la BD para buscar asignación ID: {}", mensajeInicioDeRuta.getIdAsignada());
        DonacionAsignada donacionAsignada = repoDonacionesAsignadas.findById(mensajeInicioDeRuta.getIdAsignada()).orElse(null);
        log.info("Asignación recuperada de la BD. Actualizando estado a EN_TRASLADO...");
        donacionAsignada.getDonacionesSegmentadas().forEach(s -> {
            s.cambiarEstadoActual(new EstadoDonacion(TipoEstadoDonacion.EN_TRASLADO, null, s));
        });
        notificarMensajes(donacionAsignada.getDonacionesSegmentadas().stream().map(s -> s.getDonacionInicial().getDonante().getId()).toList(),
                donacionAsignada.getNecesidadResuelta().getEntidadBeneficiaria().getId(),
                TipoEvento.INICIO_DE_RUTA);
        return "Se ha comenzado la ruta";
    }

    @Transactional
    public String entregaConfirmada(MensajeConfirmacionEntrega mensajeConfirmacionEntrega) {
        log.info("Conectando a la BD para buscar asignación ID: {}", mensajeConfirmacionEntrega.getIdAsignada());
        DonacionAsignada donacionAsignada = repoDonacionesAsignadas.findById(mensajeConfirmacionEntrega.getIdAsignada()).orElse(null);
        log.info("Asignación recuperada de la BD. Actualizando estado a ENTREGADA...");
        donacionAsignada.setAsignacionCompleta(new AsignacionCompleta(mensajeConfirmacionEntrega.getNroComprobante(), mensajeConfirmacionEntrega.getIdCamionAsignado())
        );
        donacionAsignada.getDonacionesSegmentadas().forEach(s -> {
            s.cambiarEstadoActual(new EstadoDonacion(TipoEstadoDonacion.ENTREGADA, null, s));
        });
        servicioBeneficiarias.seSatisfaceLaNecesidad(donacionAsignada.getNecesidadResuelta());
        notificarMensajes(donacionAsignada.getDonacionesSegmentadas().stream().map(s -> s.getDonacionInicial().getDonante().getId()).toList(),
                donacionAsignada.getNecesidadResuelta().getEntidadBeneficiaria().getId(),
                TipoEvento.ENTREGA_REALIZADA);

        return "La entrega de las donaciones ya ha sido recibida";
    }

    @Transactional
    public String entregaFallida(MensajeEntregaFallida mensajeEntregaFallida) {
        log.info("Conectando a la BD para buscar asignación ID: {}", mensajeEntregaFallida.getIdAsignada());
        DonacionAsignada donacionAsignada = repoDonacionesAsignadas.findById(mensajeEntregaFallida.getIdAsignada()).orElse(null);
        log.info("Asignación recuperada de la BD. Actualizando estado a ENTREGA_FALLIDA...");
        donacionAsignada.getDonacionesSegmentadas().forEach(s -> {
            s.cambiarEstadoActual(new EstadoDonacion(TipoEstadoDonacion.ENTREGA_FALLIDA, mensajeEntregaFallida.getJustificacion(), s));
        });
        if (!mensajeEntregaFallida.getSePuedeReplanificar()) {
            log.info("Entrega no replanificable. Reasignando bienes y conectando a la BD para eliminar la asignación ID: {}", donacionAsignada.getId());
            reasignarBienesADonaciones(donacionAsignada);
            donacionAsignada.desvincularSegmentadas();
            repoDonacionesAsignadas.deleteById(donacionAsignada.getId());
            log.info("Asignación eliminada de la BD exitosamente.");
        }

        notificarMensajes(donacionAsignada.getDonacionesSegmentadas().stream().map(s -> s.getDonacionInicial().getDonante().getId()).toList(),
                donacionAsignada.getNecesidadResuelta().getEntidadBeneficiaria().getId(),
                TipoEvento.ENTREGA_NO_SATISFACTORIA);
        return "Entrega fallida";
    }

    @Transactional
    public void reasignarBienesADonaciones(DonacionAsignada donacionAsignada) {
        Necesidad necesidad = donacionAsignada.getNecesidadResuelta();
        donacionAsignada.getDonacionesSegmentadas().forEach(donacionSegmentada -> {
            Integer cantidadBienesAsignadaANecesidad = donacionSegmentada.getCantidadBienAsignadoPorId(donacionAsignada.getNecesidadResuelta().getId());
            necesidad.quitarBienes(cantidadBienesAsignadaANecesidad);
            donacionSegmentada.sumarBienesAsignados(cantidadBienesAsignadaANecesidad);
            donacionSegmentada.cambiarEstadoActual(new EstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO, null, donacionSegmentada));
            donacionSegmentada.eliminarBienesAsignados(donacionAsignada.getNecesidadResuelta().getId());
        });
    }

    @Transactional
    public DonacionAsignada agregarDonacionADonacionAsignadaIncompleta(Long idDonacionAsignada, Long idDonacionSegmentada) {
        log.info("Conectando a la BD para buscar la asignación ID: {}", idDonacionAsignada);
        DonacionSegmentada donacionSegmentada = servicioDonacion.obtenerDonacionSegmentada(idDonacionSegmentada);
        if (donacionSegmentada.estaVencida(diasTolerablesDeVencimiento)) {
            throw new DonacionVencidaException("Esta vencida, como minimo debe tener " + diasTolerablesDeVencimiento + " dias de no vencimiento");
        }
        DonacionAsignada donacionAsignada = repoDonacionesAsignadas.findById(idDonacionAsignada).orElse(null);
        donacionAsignada.agregarDonacionSegmentada(donacionSegmentada);
        servicioBeneficiarias.asignarDonacionANecesidad(donacionAsignada.getNecesidadResuelta(), donacionSegmentada);
        comunicarAsignacionDeDonaciones(donacionSegmentada.getDonacionInicial().getDonante(), donacionAsignada.getNecesidadResuelta().getEntidadBeneficiaria());
        if (donacionAsignada.sePuedePlanificarEnvio()) {
            comunicador.enviarDonacionAsignada(donacionAsignada, restClientBrokerLogistica);
        }
        return donacionAsignada;
    }

    public void comunicarAsignacionDeDonaciones(Donante donante, EntidadBeneficiaria entidad) {
        String nombre = (donante.getPersona() instanceof PersonaHumana ph)
                ? ph.getNombre()
                : ((PersonaJuridica) donante.getPersona()).getRazonSocial();
        comunicador.comunicarMensaje(
                nombre,
                donante.obtenerContactoPredeterminado().getCorreoElectronico(),
                donante.obtenerContactoPredeterminado().getTelefono(),
                donante.obtenerContactoPredeterminado().getTipo(),
                TipoEvento.DONACION_ASIGNADA_DONANTE, restClientMensajes);

        comunicador.comunicarMensaje(
                entidad.getRazonSocial(),
                entidad.getCorreoRepresentante(),
                entidad.getTelefono(),
                MedioNotificacion.EMAIL,
                TipoEvento.DONACION_ASIGNADA_ENTIDAD, restClientMensajes);
    }

    @Transactional
    public DonacionAsignada asignarDonacionAEntidadConNecesidad(Long idDonacionSegmentada, Long idEntidad, Long idNecesidad) {
        DonacionSegmentada donacionSegmentada = servicioDonacion.obtenerDonacionSegmentada(idDonacionSegmentada);
        if (donacionSegmentada.estaVencida(diasTolerablesDeVencimiento)) {
            throw new DonacionVencidaException("Esta vencida, como minimo debe tener " + diasTolerablesDeVencimiento + " dias de no vencimiento");
        }
        EntidadBeneficiaria entidad = servicioBeneficiarias.getEntidadById(idEntidad);
        Necesidad necesidad;
        if (idNecesidad != -1) {
            necesidad = servicioBeneficiarias.buscarNecesidadDeEntidad(idNecesidad);
        } else {
            necesidad = entidad.getNecesidades().stream().filter(n -> n.getSubcategoria().getNombre().equals(donacionSegmentada.getSubcategoria().getNombre())).findFirst().orElse(null);
        }

        servicioBeneficiarias.asignarDonacionANecesidad(necesidad, donacionSegmentada);

        Donacion donacionOriginal = servicioDonacion.buscarDonacionPorIdSegmentada(idDonacionSegmentada);
        donacionSegmentada.cambiarEstadoActual(new EstadoDonacion(TipoEstadoDonacion.ASIGNACION_REALIZADA, null, donacionSegmentada));

        DonacionAsignada donacionFinal = new DonacionAsignada(List.of(donacionSegmentada), necesidad);
        log.info("Conectando a la BD para guardar la nueva asignación de donación...");
        repoDonacionesAsignadas.save(donacionFinal);
        log.info("Asignación de donación guardada con éxito en la BD.");

        Donante donante = donacionSegmentada.getDonacionInicial().getDonante();
        comunicarAsignacionDeDonaciones(donante, entidad);
        if (donacionFinal.sePuedePlanificarEnvio()) {
            comunicador.enviarDonacionAsignada(donacionFinal, restClientBrokerLogistica);
        }
        return donacionFinal;
    }
    public ServicioDonacionAsignada(
            ServicioDonantes servicioDonantes,
            ServicioDonacion servicioDonacion,
            ServicioBeneficiarias servicioBeneficiarias,
            RepoDonacionesAsignadas repoDonacionesAsignadas,
            @Qualifier("restClientMensajes") RestClient restClientMensajes,
            @Qualifier("restClientBrokerLogistica") RestClient restClientBrokerLogistica,
            Comunicador comunicador) {
        this.servicioDonantes = servicioDonantes;
        this.servicioDonacion = servicioDonacion;
        this.servicioBeneficiarias = servicioBeneficiarias;
        this.repoDonacionesAsignadas = repoDonacionesAsignadas;
        this.restClientMensajes = restClientMensajes;
        this.restClientBrokerLogistica = restClientBrokerLogistica;
        this.comunicador = comunicador;
    }
}
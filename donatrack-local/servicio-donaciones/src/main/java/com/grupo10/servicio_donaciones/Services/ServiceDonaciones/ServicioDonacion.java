package com.grupo10.servicio_donaciones.Services.ServiceDonaciones;

import com.grupo10.servicio_donaciones.Services.ServiceDonantes.ServicioDonantes;
import com.grupo10.servicio_donaciones.comunicador.Comunicador;
import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.*;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.Donante;
import com.grupo10.servicio_donaciones.repositorios.RepoDonaciones;
import com.grupo10.servicio_donaciones.repositorios.RepoDonacionesAsignadas;
import com.grupo10.servicio_donaciones.repositorios.RepoDonantes;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
//@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServicioDonacion {
    private final RepoDonaciones repoDonaciones;
    private final RepoDonacionesAsignadas repoDonacionesAsignadas;
    private final RepoDonantes repoDonantes;
    private final ServicioDonantes servicioDonantes;
    @Qualifier("restClientIncentivos")
    private final RestClient restClientIncentivos;
    private final Comunicador comunicador;

    public List<Donacion> getAllDonaciones(Long idDonante) {
        log.info("Conectando a la BD para consultar donaciones del donante ID: {}", idDonante);
        List<Donacion> result = repoDonaciones.findByDonanteId(idDonante);
        log.info("Donaciones del donante ID {} recuperadas de la BD.", idDonante);
        return result;
    }

    public Donacion getDonacionById(Long idDonacion) {
        log.info("Conectando a la BD para buscar donación ID: {}", idDonacion);
        Donacion result = repoDonaciones.findById(idDonacion).orElse(null);
        log.info("Donación ID {} recuperada de la BD.", idDonacion);
        return result;
    }

    public Donacion buscarDonacionPorIdSegmentada(Long idSegmentada) {
        log.info("Conectando a la BD para buscar donación por ID de segmentada: {}", idSegmentada);
        Donacion result = repoDonaciones.findByDonacionesSegmentadasId(idSegmentada).orElse(null);
        log.info("Búsqueda en BD por ID de segmentada finalizada.");
        return result;
    }

    public List<DonacionSegmentada> obtenerDonacionesSegmentadasEnDeposito() {
        log.info("Conectando a la BD para consultar donaciones segmentadas en depósito...");
        List<DonacionSegmentada> result = repoDonaciones.obtenerDonacionesSegmentadasPorEstado(TipoEstadoDonacion.EN_DEPOSITO);
        log.info("Donaciones segmentadas en depósito recuperadas de la BD.");
        return result;
    }

    public List<DonacionAsignada> obtenerDonacionesAsignadas() {
        log.info("Conectando a la BD para obtener todas las donaciones asignadas...");
        List<DonacionAsignada> result = repoDonacionesAsignadas.findAll();
        log.info("Donaciones asignadas recuperadas de la BD.");
        return result;
    }

    public List<DonacionSegmentada> obtenerDonacionesSegmentadas(Long idDonante) {
        log.info("Conectando a la BD para obtener donaciones segmentadas del donante ID: {}", idDonante);
        List<DonacionSegmentada> result = repoDonaciones.getAllSegmentadasWithIdDonacionAndIdDonante(idDonante);
        log.info("Donaciones segmentadas recuperadas de la BD.");
        return result;
    }

    public List<DonacionSegmentada> obtenerDonacionesSegmentadasPorEstado(Long idDonante, TipoEstadoDonacion estadoDonacion) {
        log.info("Conectando a la BD para consultar donaciones segmentadas por estado {} para el donante ID: {}", estadoDonacion, idDonante);
        List<DonacionSegmentada> result = repoDonaciones.getAllSegmentadasWithEstadoDonacionAndIdDonante(idDonante, estadoDonacion);
        log.info("Donaciones segmentadas por estado recuperadas de la BD.");
        return result;
    }

    public List<DonacionSegmentada> obtenerDonacionesSegmentadasPorSubcategoria(Long idDonante, String subcategoria) {
        log.info("Conectando a la BD para consultar segmentadas por subcategoría '{}' para donante ID: {}", subcategoria, idDonante);
        List<DonacionSegmentada> result = repoDonaciones.getAllSegmentadasWithSubcategoriaAndIdDonante(idDonante, subcategoria);
        log.info("Donaciones segmentadas por subcategoría recuperadas de la BD.");
        return result;
    }

    public List<DonacionSegmentada> obtenerDonacionesSegmentadasPorCategoria(Long idDonante, Long idCategoria) {
        log.info("Conectando a la BD para consultar segmentadas por categoría ID {} para donante ID: {}", idCategoria, idDonante);
        List<DonacionSegmentada> result = repoDonaciones.getAllSegmentadasWithCategoriaAndIdDonante(idDonante, idCategoria);
        log.info("Donaciones segmentadas por categoría recuperadas de la BD.");
        return result;
    }

    public DonacionSegmentada obtenerDonacionSegmentada(Long idSegmentada) {
        log.info("Conectando a la BD para buscar donación segmentada ID: {}", idSegmentada);
        DonacionSegmentada result = repoDonaciones.findByDonacionSegmentadaId(idSegmentada).orElse(null);
        log.info("Donación segmentada ID {} recuperada de la BD.", idSegmentada);
        return result;
    }

    @Transactional
    public Donacion createDonacion(Donacion donacion, Long idDonante) {
        log.info("Conectando a la BD para obtener donante ID: {}", idDonante);
        Donante donante = repoDonantes.findById(idDonante).orElse(null);
        donacion.setDonante(donante);
        donante.agregarDonacion(donacion);
        donante.setUltimaInteraccion(LocalDateTime.now());
        donacion.setearRelaciones();
        log.info("Conectando a la BD para guardar nueva donación...");
        repoDonaciones.save(donacion);
        log.info("Donación guardada en la BD exitosamente.");
        servicioDonantes.setearCategorias(donante);
        comunicador.enviarDonanteActualizado(donante, restClientIncentivos);
        return donacion;
    }

    @Transactional
    public Donacion updateDonacion(Long idDonacion, Donacion updateDonacion) {
        log.info("Conectando a la BD para buscar donación a actualizar ID: {}", idDonacion);
        Donacion donacion = repoDonaciones.findById(idDonacion).orElse(null);
        log.info("Conectando a la BD para buscar donante asociado...");
        Donante donante = repoDonantes.findById(donacion.getDonante().getId()).orElse(null);
        donacion.setDescripcionGeneral(updateDonacion.getDescripcionGeneral());
        donacion.setFechaRegistro(updateDonacion.getFechaRegistro());
        donacion.setBienesDeEntrada(updateDonacion.getBienesDeEntrada());
        donacion.setearRelaciones();
        donante.setUltimaInteraccion(LocalDateTime.now());
        servicioDonantes.setearCategorias(donante);
        comunicador.enviarDonanteActualizado(donante, restClientIncentivos);
        log.info("Donación ID {} actualizada exitosamente en la BD.", idDonacion);
        return donacion;
    }

    @Transactional
    public String deleteDonacion(Long idDonacion) {
        log.info("Conectando a la BD para buscar donación a eliminar ID: {}", idDonacion);
        Donacion donacion = repoDonaciones.findById(idDonacion).orElse(null);
        Donante donante = donacion.getDonante();
        donante.eliminarDonacion(donacion.getId());
        donacion.getDonacionesSegmentadas().forEach(DonacionSegmentada::desvincularAsignadas);
        log.info("Conectando a la BD para eliminar la donación ID: {}", idDonacion);
        repoDonaciones.delete(donacion);
        log.info("Donación ID {} eliminada de la BD exitosamente.", idDonacion);
        comunicador.enviarDonanteActualizado(donante, restClientIncentivos);
        return "Donacion borrada";
    }

    @Transactional
    public String actualizarDonacionAVencida(Long idDonacion, Long idSegmentada, EstadoDonacion estadoDonacion) {
        log.info("Conectando a la BD para buscar donación ID: {} a marcar como vencida", idDonacion);
        Donacion donacion = repoDonaciones.findById(idDonacion).orElse(null);
        DonacionSegmentada ds = donacion.buscarPorIdSegmentada(idSegmentada);
        ds.cambiarEstadoActual(estadoDonacion);
        ds.setearEstadosHistoricos();
        log.info("Estado de donación segmentada ID {} actualizado a vencida en la BD.", idSegmentada);
        return "Donacion actualizada";
    }
    public ServicioDonacion(
        RepoDonaciones repoDonaciones,
        RepoDonacionesAsignadas repoDonacionesAsignadas,
        RepoDonantes repoDonantes,
        ServicioDonantes servicioDonantes,
        @Qualifier("restClientIncentivos") RestClient restClientIncentivos,
        Comunicador comunicador) {
    this.repoDonaciones = repoDonaciones;
    this.repoDonacionesAsignadas = repoDonacionesAsignadas;
    this.repoDonantes = repoDonantes;
    this.servicioDonantes = servicioDonantes;
    this.restClientIncentivos = restClientIncentivos;
    this.comunicador = comunicador;
    }
}
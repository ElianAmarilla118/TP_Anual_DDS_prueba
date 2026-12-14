package com.grupo10.servicio_donaciones.Services.ServiceAsignacion;

import com.grupo10.servicio_donaciones.Services.ServiceBeneficiarias.ServicioBeneficiarias;
import com.grupo10.servicio_donaciones.Services.ServiceDonaciones.ServicioDonacion;
import com.grupo10.servicio_donaciones.donaciones.dominio.algoritmosAsignacion.IAlgoritmoAsignacion;
import com.grupo10.servicio_donaciones.donaciones.dominio.algoritmosAsignacion.RankingEntidadBeneficiaria;
import com.grupo10.servicio_donaciones.donaciones.dominio.algoritmosAsignacion.SegmentadaRankings;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Data
@Transactional(readOnly = true)
public class ServicioAsignacion {
    private final ServicioBeneficiarias servicioBeneficiarias;
    private final ServicioDonacion servicioDonacion;
    private final List<IAlgoritmoAsignacion> algoritmos;
    private List<SegmentadaRankings> rankings = new ArrayList<>();

    public List<SegmentadaRankings> obtenerRankings() {
        return rankings;
    }

    @Transactional
    @Scheduled(cron = "${horario-baja-carga.cron}")
    public String generarRanking() {
        log.info("Iniciando proceso de generación de rankings de asignación...");
        if (!this.rankings.isEmpty()) {
            this.rankings.clear();
        }
        servicioDonacion.obtenerDonacionesSegmentadasEnDeposito().forEach(donacionSegmentada -> {
            List<RankingEntidadBeneficiaria> rankAux = new ArrayList<>();
            algoritmos.forEach(algoritmo -> {
                rankAux.addAll(algoritmo.rankear(donacionSegmentada, servicioBeneficiarias.getAllEntidades()));
            });
            rankings.add(new SegmentadaRankings(donacionSegmentada, rankAux));
        });
        log.info("Rankings de asignación creados exitosamente. Total asignaciones procesadas: {}", rankings.size());
        return "Rankings creados exitosamente";
    }

    public List<RankingEntidadBeneficiaria> filtrarEntidades(Long idDonacion) {
        log.info("Filtrando entidades en los rankings para la donación ID: {}", idDonacion);
        Optional<SegmentadaRankings> segmentadaRankings = rankings.stream().filter(r -> r.getSegmentada().getId().equals(idDonacion))
                .findFirst();
        if (segmentadaRankings.isEmpty()) {
            log.info("No se encontraron rankings para la donación ID: {}", idDonacion);
            return List.of();
        }
        var result = Optional.of(segmentadaRankings.get().getRankings()
                        .stream().filter(ranking ->
                                segmentadaRankings.get().getRankings().stream().anyMatch(otroRanking ->
                                        !otroRanking.getAlgoritmoUsado().equals(ranking.getAlgoritmoUsado()) &&
                                                otroRanking.getEntidadBeneficiaria().equals(ranking.getEntidadBeneficiaria())
                                )
                        ).toList())
                .filter(rankings -> !rankings.isEmpty())
                .orElseGet(() -> segmentadaRankings.get().getRankings());
        log.info("Filtrado de entidades completado para la donación ID: {}", idDonacion);
        return result;
    }
}
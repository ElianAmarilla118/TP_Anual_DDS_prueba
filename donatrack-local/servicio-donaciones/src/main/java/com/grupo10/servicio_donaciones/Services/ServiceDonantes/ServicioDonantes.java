package com.grupo10.servicio_donaciones.Services.ServiceDonantes;

import com.grupo10.servicio_donaciones.Services.KeyclockService.KeycloakAdminService;
import com.grupo10.servicio_donaciones.comunicador.Comunicador;
import com.grupo10.servicio_donaciones.donaciones.dominio.Importador.Importador;
import com.grupo10.servicio_donaciones.donaciones.dominio.categoria.Categoria;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.Donante;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.PersonaHumana;
import com.grupo10.servicio_donaciones.donaciones.dominio.donante.PersonaJuridica;
import com.grupo10.servicio_donaciones.donaciones.mensajes.TipoEvento;
import com.grupo10.servicio_donaciones.repositorios.RepoCategorias;
import com.grupo10.servicio_donaciones.repositorios.RepoDonantes;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
//@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServicioDonantes {
    private final Importador importadorCSV = Importador.GetInstance();
    private final RepoDonantes repoDonantes;
    private final RepoCategorias repoCategorias;
    @Qualifier("restClientIncentivos")
    private final RestClient restClientIncentivos;
    @Qualifier("restClientMensajes")
    private final RestClient restClientMensajes;
    private final Comunicador comunicador;
    private final KeycloakAdminService keycloakAdminService;
    @PersistenceContext
    private final EntityManager entityManager;

    public List<Donante> getAllPersonas() {
        log.info("Conectando a la BD para obtener la lista de todos los donantes...");
        List<Donante> result = repoDonantes.findAll();
        log.info("Lista de donantes recuperada con éxito de la BD.");
        return result;
    }

    public Donante obtenerPersonaPorDocumento(String tipoD, String doc) {
        log.info("Conectando a la BD para buscar donante por tipo de doc '{}' y número '{}'", tipoD, doc);
        Donante result = repoDonantes.findByDoc(tipoD, doc).orElse(null);
        log.info("Búsqueda de donante por documento en la BD finalizada.");
        return result;
    }

    public Donante obtenerPorId(Long id) {
        log.info("Conectando a la BD para buscar donante por ID: {}", id);
        Donante result = repoDonantes.findById(id).orElse(null);
        log.info("Búsqueda de donante por ID en la BD finalizada.");
        return result;
    }

    public Donante obtenerPorEmail(String email) {
        log.info("Conectando a la BD para buscar donante por correo: {}", email);
        Donante result = repoDonantes.buscarPorCorreoIgnoreCase(email).orElse(null);
        log.info("Búsqueda de donante por correo en la BD finalizada.");
        return result;
    }

    @Transactional
    public void setearCategorias(Donante persona) {
        persona.getDonaciones().forEach(d -> {
            d.getBienesDeEntrada().forEach(bien -> {
                log.info("Conectando a la BD para obtener referencia de categoría ID: {}", bien.getSubcategoria().getCategoria().getId());
                Categoria categoria = repoCategorias.getReferenceById(bien.getSubcategoria().getCategoria().getId());
                log.info("Referencia de categoría obtenida de la BD.");
                bien.getSubcategoria().setCategoria(categoria);
            });
        });
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void revisarPresenciaEnPlataforma() {
        log.info("Conectando a la BD para consultar donantes e inactividad en la plataforma...");
        LocalDateTime limite = LocalDateTime.now().minusDays(20);
        repoDonantes.findAll().forEach(donante -> {
            if (donante.getUltimaInteraccion().isBefore(limite)) {
                String nombre = (donante.getPersona() instanceof PersonaHumana ph)
                        ? ph.getNombre()
                        : ((PersonaJuridica) donante.getPersona()).getRazonSocial();
                comunicador.comunicarMensaje(
                        nombre,
                        donante.obtenerContactoPredeterminado().getCorreoElectronico(),
                        donante.obtenerContactoPredeterminado().getTelefono(),
                        donante.obtenerContactoPredeterminado().getTipo(),
                        TipoEvento.DONANTE_INACTIVO, restClientMensajes);
            }
        });
        log.info("Revisión de presencia en plataforma finalizada.");
    }

    @Transactional
    public Donante createPersona(Donante persona) {
        persona.setUltimaInteraccion(LocalDateTime.now());
        log.info("Conectando a la BD para guardar el nuevo donante...");
        repoDonantes.save(persona);
        log.info("Donante guardado exitosamente en la BD.");
        comunicador.enviarDonante(persona, restClientIncentivos);
        return persona;
    }

    @Transactional
    private List<Donante> revisarDonantesRepetidos(List<Donante> donantes) {
        List<Donante> donantesAProcesar = new ArrayList<>();
        Set<String> correosExistentesInDB = repoDonantes.findAllCorreosSet();

        for (Donante donanteCSV : donantes) {
            String correo = donanteCSV.obtenerContactoPredeterminado().getCorreoElectronico().toLowerCase();

            if (correosExistentesInDB.contains(correo)) {
                // Si existe, UPDATE
                Optional<Donante> existenteEnDB = repoDonantes.buscarPorCorreoIgnoreCase(correo);
                if (existenteEnDB.isPresent()) {
                    Donante donanteAActualizar = existenteEnDB.get();
                    donanteAActualizar.setPersona(donanteCSV.getPersona());
                    donanteAActualizar.setMediosDeContacto(donanteCSV.getMediosDeContacto());
                    donantesAProcesar.add(donanteAActualizar);
                }
            } else {
                // Si es nuevo, INSERT
                donantesAProcesar.add(donanteCSV);
            }
        }
        return donantesAProcesar;
    }
    
    public void crearUsuarioKeycloak(Donante donante, String email, String adminToken) {
        if (adminToken == null) {
            adminToken = keycloakAdminService.obtenerAdminToken();
        }
        String targetEmail = (email != null && !email.isBlank()) ? email : donante.obtenerContactoPredeterminado().getCorreoElectronico();
        String clave = "Tmp_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10) + "!A9";

        log.info("Iniciando llamada al servicio Keycloak para crear usuario con email: {} e id: {}", targetEmail, donante.getId());
        keycloakAdminService.crearUsuarioEnKeycloak(
                targetEmail,
                clave,
                "ROLE_DONANTE",
                adminToken
        );
        log.info("Usuario creado en el servicio Keycloak exitosamente para email: {} e id: {}", targetEmail, donante.getId());

        //Avisar credencial a donante
        String nombre = (donante.getPersona() instanceof PersonaHumana ph)
                ? ph.getNombre()
                : ((PersonaJuridica) donante.getPersona()).getRazonSocial();

        CompletableFuture.runAsync(() -> {
            try {
                comunicador.enviarCredenciales(
                        clave,
                        nombre,
                        targetEmail,
                        donante.obtenerContactoPredeterminado().getTelefono(),
                        donante.obtenerContactoPredeterminado().getTipo(),
                        TipoEvento.USUARIO_CREADO,
                        restClientMensajes
                );
            } catch (Exception e) {
                log.error("No se pudo enviar notificación a {}: {}", targetEmail, e.getMessage());
            }
        });
    }


    public List<Donante> iniciarImportacionCSV(MultipartFile archivo) {
        log.info("Iniciando importación de donantes desde archivo CSV...");
        return importadorCSV.importarCsv(archivo);
    }

    @Async
    @Transactional
    public void importarCSV(List<Donante> donantes) {
        try {
            log.info("Conectando a la BD para consultar la cantidad actual de donantes...");
            Long cantDonantesAnteriores = repoDonantes.count();
            List<Donante> importados = revisarDonantesRepetidos(donantes);
            if (!importados.isEmpty()) {
                log.info("Guardando {} donantes en la BD por lotes...", importados.size());
                guardarPorLotes(importados);
                log.info("Archivo importado correctamente - Cantidad de registros creados: {}", ((repoDonantes.count()) - cantDonantesAnteriores));

                SecurityContext context = SecurityContextHolder.getContext();
                new Thread(() -> {
                    SecurityContextHolder.setContext(context);
                    try {
                        procesarKeycloak(importados);
                    } finally {
                        SecurityContextHolder.clearContext();
                    }
                }).start();
                new Thread(() -> notificarIncentivos(importados)).start();
            }
        } catch (Exception e) {
            log.error("Error al procesar la importación masiva de CSV", e);
        }
    }

    public void guardarPorLotes(List<Donante> importados) {
        int batchSize = 1000;
        for (int i = 0; i < importados.size(); i += batchSize) {
            int fin = Math.min(i + batchSize, importados.size());
            List<Donante> lote = importados.subList(i, fin);
            repoDonantes.saveAll(lote);
            entityManager.flush();
            entityManager.clear();
            log.info("Progreso guardado: {} / {} donantes...", fin, importados.size());
        }
    }

    private void procesarKeycloak(List<Donante> donantes) {
        ExecutorService pool = Executors.newFixedThreadPool(10);
        AtomicReference<String> tokenRef = new AtomicReference<>(keycloakAdminService.obtenerAdminToken());

        donantes.forEach(d -> pool.submit(() -> {
            int reintentos = 0;
            while (true) {
                try {
                    crearUsuarioKeycloak(d, d.obtenerContactoPredeterminado().getCorreoElectronico(), tokenRef.get());
                    break;
                } catch (Exception ex) {
                    if (ex.getMessage() != null && ex.getMessage().contains("401") && reintentos == 0) {
                        log.info("Token expirado, obteniendo nuevo...");
                        tokenRef.set(keycloakAdminService.obtenerAdminToken());
                        reintentos++;
                        continue;
                    }
                    log.error("Error Keycloak para donante {}: {}", d.getId(), ex.getMessage());
                    break;
                }
            }
        }));
        pool.shutdown();
        try {
            pool.awaitTermination(1, TimeUnit.HOURS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("Keycloak completado: {} usuarios", donantes.size());
    }

    private void notificarIncentivos(List<Donante> donantes) {
        ExecutorService pool = Executors.newFixedThreadPool(5);
        donantes.forEach(d -> pool.submit(() -> {
            try {
                log.info("Enviando donante al servicio de incentivos con id: {} ", d.getId());
                comunicador.enviarDonante(d, restClientIncentivos);
            } catch (Exception ex) {
                log.error("Error Incentivos para donante {}: {}", d.getId(), ex.getMessage());
            }
        }));
        pool.shutdown();
        try {
            pool.awaitTermination(1, TimeUnit.HOURS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("Incentivos completado: {} notificados", donantes.size());
    }

    @Transactional
    public Donante updateDonante(Long id, Donante updateDonante) {
        log.info("Conectando a la BD para buscar donante a actualizar ID: {}", id);
        Donante donante = repoDonantes.findById(id).orElse(null);
        log.info("Donante encontrado en BD. Actualizando atributos...");
        donante.setPersona(updateDonante.getPersona());
        donante.setUltimaInteraccion(LocalDateTime.now());
        donante.setMediosDeContacto(updateDonante.getMediosDeContacto());
        setearCategorias(donante);
        comunicador.enviarDonanteActualizado(donante, restClientIncentivos);
        log.info("Donante ID {} actualizado exitosamente en la BD.", id);
        return donante;
    }

    @Transactional
    public String deletePersona(Long id) {
        log.info("Conectando a la BD para buscar donante con donaciones ID: {}", id);
        Donante donante = repoDonantes.findByIdWithDonaciones(id).orElse(null);
        if (donante != null) {
            donante.desvincularRelaciones();
            log.info("Conectando a la BD para eliminar donante ID: {}", id);
            repoDonantes.delete(donante);
            log.info("Donante ID {} eliminado de la BD exitosamente.", id);
        }
        comunicador.avisarDonanteEliminado(id, restClientIncentivos);
        return "Donante borrado";
    }
    public ServicioDonantes(
        RepoDonantes repoDonantes,
        RepoCategorias repoCategorias,
        @Qualifier("restClientIncentivos") RestClient restClientIncentivos,
        @Qualifier("restClientMensajes") RestClient restClientMensajes,
        Comunicador comunicador,
        KeycloakAdminService keycloakAdminService,
        EntityManager entityManager) {
    this.repoDonantes = repoDonantes;
    this.repoCategorias = repoCategorias;
    this.restClientIncentivos = restClientIncentivos;
    this.restClientMensajes = restClientMensajes;
    this.comunicador = comunicador;
    this.keycloakAdminService = keycloakAdminService;
    this.entityManager = entityManager;
    }
}
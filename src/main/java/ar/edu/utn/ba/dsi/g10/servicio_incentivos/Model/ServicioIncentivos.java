package ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.DTO.Integracion.DonacionDTO;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.DTO.Integracion.DonacionMapper;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.DTO.Integracion.DonanteDTO;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.DTO.Integracion.MedioContacto;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.DTO.Integracion.MedioContactoDTO;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.DTO.Integracion.MensajeConfirmacionIncentivosDTO;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.Misiones.CatalogoMisiones;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;



import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.Perfil.DatosDonante;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.Misiones.Insignia;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.Misiones.Mision;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.Perfil.DonacionImportada;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.Perfil.PerfilDonante;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.Perfil.ProgresoMision;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.Ranking.PosicionRanking;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Repository.RepositorioPerfiles;
import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.CategoriasDonante.CategoriaDonante;
/*<<<<<<< HEAD
=======
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.List;
>>>>>>> d1de2abbcb740c34e73ef770a5a6216c902a9c8d
*/



@Service
@Transactional
public class ServicioIncentivos {
    private final RepositorioPerfiles repo;
    private final CatalogoMisiones catalogoMisiones;
    private final DonacionMapper donacionMapper; // 1. Inyección del Mapper

   
    private final RestClient restClientMensajes;


    public ServicioIncentivos(RepositorioPerfiles repo,
                              CatalogoMisiones catalogoMisiones,
                              DonacionMapper donacionMapper,
                               @Qualifier("restClientMensajes") RestClient restClientMensajes) { // 2. Constructor actualizado
        this.repo = repo;
        this.catalogoMisiones = catalogoMisiones;
        this.donacionMapper = donacionMapper;
        this.restClientMensajes = restClientMensajes;
    }

    // 3. Nuevo método para ser llamado desde IncentivosController recibiendo el DTO
    public void procesarNuevaDonacionDTO(Long donanteId,DonacionDTO donacionDTO) {
        if (donacionDTO == null) {
            return;
        }
        DonacionImportada donacion = donacionMapper.aDonacionImportada(donanteId,donacionDTO);
        this.procesarNuevaDonacion(donanteId, donacion);
    }

    public void procesarNuevaDonacionDTO(long donanteId, DonacionDTO donacionDTO) {
        if (donacionDTO == null) {
            return;
        }
        DonacionImportada donacion = donacionMapper.aDonacionImportada(donanteId,donacionDTO);
        this.procesarNuevaDonacion(donanteId, donacion);
    }

    //

    public void procesarNuevaDonacion(long donanteID, DonacionImportada donacion) {
        PerfilDonante perfilAsociado = obtenerPerfil(donanteID);
        if (perfilAsociado == null || donacion == null) {
            return;
        }
         
        //Esto esta mal, revisar. #6
        perfilAsociado.sumarDonacion();
        // Evalúa racha mensual del donante
        perfilAsociado.verificarRachaDonaciones(donacion.getFechaDonacion());

        // Actualiza el progreso de la misión actual con la nueva donación
        ProgresoMision progresoAsociado = perfilAsociado.getProgreso();
        if (progresoAsociado != null) {
            progresoAsociado.actualizar(donacion);
        }

        // Otorga insignia si completó la misión
        verificarYCompletarMision(perfilAsociado);

        // Promueve de categoría si alcanzó el 100% de progreso
        // verificarSubidaCategoria(perfilAsociado);

    }

    public void procesarDonacionEntregada(long donanteID, DonacionImportada donacion) {
        //#2: Viene del broker.
        // Ahora mismo, los progresos de las misiones se verifican con las donaciones obtenidas del servicio de donaciones, no con las entregadas. Revisar logica de negocio en general del tp. TODO: #1. 

        PerfilDonante perfilAsociado = obtenerPerfil(donanteID);
        if (perfilAsociado == null || donacion == null) {  
            return;
        }
        else {
            //ProgresoMision(o no)... Cargar datos.. etc. 
        }
    }

    @Transactional(readOnly = true)
    public Mision getMisionActual(long donanteID) {
        PerfilDonante perfil = obtenerPerfil(donanteID);
        return perfil != null ? perfil.getMisionActual() : null;
    }

    @Transactional(readOnly = true)
    public List<Insignia> getInsignias(long donanteId) {
        PerfilDonante perfil = obtenerPerfil(donanteId);
        return perfil != null ? perfil.getInsignias() : null;
    }

    @Transactional(readOnly = true)
    public PerfilDonante getMetricas(long donanteID) {
        return obtenerPerfil(donanteID);
    }

   public void enviarInsigniaAN8N(PerfilDonante perfil) {
    if (perfil == null || perfil.getInsignias().isEmpty()) return;
    try {
        RestTemplate restTemplate = new RestTemplate();
        Insignia ultimaInsignia = perfil.getInsignias().get(perfil.getInsignias().size() - 1);

        Map<String, Object> body = new HashMap<>();
        body.put("user", perfil.getDonanteID());
        body.put("userName", perfil.getNombre() != null ? perfil.getNombre() : "Donante #" + perfil.getDonanteID());
        body.put("badge", ultimaInsignia.getNombre());
        body.put("description", ultimaInsignia.getDescripcion());

        restTemplate.postForEntity("http://localhost:5678/webhook/Insignias", body, String.class);
    } catch (Exception e) {
        System.out.println("Error enviando evento a n8n: " + e.getMessage());
    }
}

private void verificarYCompletarMision(PerfilDonante perfilDonante) {
    if (perfilDonante == null || !perfilDonante.misionCompletada()) {
        return;
    }

    Mision misionCompletada = perfilDonante.getMisionActual();
    boolean seOtorgoInsignia = perfilDonante.otorgarInsigniaSiCorresponde();

    if (seOtorgoInsignia) {
        notificarEvento(
                perfilDonante,
                "MISION_CUMPLIDA",
                "¡Misión completada en DonaTrack!",
                "Completaste la misión '" + misionCompletada.getNombre() + "' y obtuviste una nueva insignia."
        );
        enviarInsigniaAN8N(perfilDonante);
    }

    // Buscar siguiente misión en la misma categoría a través de CatalogoMisiones
    var siguienteMisionOpt = catalogoMisiones.obtenerSiguienteMision(misionCompletada);
    if (siguienteMisionOpt.isPresent()) {
        perfilDonante.asignarMision(siguienteMisionOpt.get());
    } else {
        // Completó todas las misiones de la categoría actual -> asciende de categoría
        String categoriaAnterior = perfilDonante.getCategoria();
        perfilDonante.subirCategoria();
        String categoriaNueva = perfilDonante.getCategoria();

        if (!categoriaAnterior.equals(categoriaNueva)) {
            notificarEvento(
                    perfilDonante,
                    "CAMBIO_CATEGORIA",
                    "¡Subiste de categoría en DonaTrack!",
                    "Alcanzaste la categoría " + categoriaNueva + "."
            );

            if (perfilDonante.getCategoriaDonante() != null) {
                var catEnum = perfilDonante.getCategoriaDonante().getCategoriaEnum();
                catalogoMisiones.obtenerPrimeraMisionDeCategoria(catEnum)
                        .ifPresent(perfilDonante::asignarMision);
            }
        }
    }

    this.guardarPerfil(perfilDonante);
}



    @Transactional(readOnly = true)
    public List<PosicionRanking> getRanking(int tamaño) {
           return repo.obtenerRankingMensualNativo().stream()
            .limit(tamaño)
            .toList();
    }

    private PerfilDonante obtenerPerfil(long donanteID) {
        return repo != null ? repo.getxId(donanteID) : null;
    }



    public void asignarNuevaMision(long donanteID, Mision nuevaMision) {
        PerfilDonante perfil = obtenerPerfil(donanteID);
        if (perfil != null && nuevaMision != null) {
            perfil.setMisionActual(nuevaMision);

            ProgresoMision nuevoProgreso = new ProgresoMision(perfil, nuevaMision, java.time.LocalDate.now());
            nuevoProgreso.setProgresoActual(0.0);
            perfil.getHistorialMisiones().add(nuevoProgreso);
        }
    }


    //revisar cron
    @Transactional
    @Scheduled(cron = "0 59 23 L * ?")
    public void reiniciarRanking() { // CAMBIA EL CORCHETE/LLAVE POR ESTA LLAVE DE APERTURA
    repo.reiniciarRankingMensual();
    System.out.println("Se ha reinventado el ranking mensual exitosamente.");   
    }

    //reiniciarRanking() manual


    public void guardarPerfil(PerfilDonante perfil) {
        repo.guardar(perfil);
    }


    public boolean eliminarPerfil(long donanteId) {
        return repo.eliminar(donanteId);
    }



    public PerfilDonante crearPerfil(long donanteId) {
        CategoriaDonante categoriaInicial = new CategoriaDonante();
        Mision misionInicial = catalogoMisiones.obtenerPrimeraMision();
        PerfilDonante nuevoPerfil = new PerfilDonante(donanteId, categoriaInicial, misionInicial);
        repo.guardar(nuevoPerfil);
        return nuevoPerfil;
    }


  @Transactional
public PerfilDonante crearPerfilDesdeDTO(DonanteDTO donanteDTO) {
    if (donanteDTO == null || donanteDTO.getId() == null) {
        return null;
    }

    Long donanteId = donanteDTO.getId();
    MedioContacto medioActualizado = null;
    MedioContactoDTO medioDTO = donanteDTO.getContactoPredeterminado();

    if (medioDTO != null) {
        medioActualizado = new MedioContacto(
                null, // Siempre null para que Hibernate haga INSERT limpio sin conflicto de ID
                medioDTO.getTipo(),
                medioDTO.getCorreo(),
                medioDTO.getTelefono()
        );
    }

    DatosDonante datosDonante = new DatosDonante(
            donanteDTO.getNombre(),
            donanteDTO.getDonaciones(),
            medioActualizado
    );

    // 1. Crear el perfil inicial con su categoría y primera misión
    PerfilDonante nuevoPerfil = crearPerfil(donanteId);
    nuevoPerfil.setDatosDonante(datosDonante);
    nuevoPerfil.cargarDatos();
    guardarPerfil(nuevoPerfil);

    // 2. Si el DTO de donaciones trae historial previo, lo procesamos
    if (donanteDTO.getDonaciones() != null && !donanteDTO.getDonaciones().isEmpty()) {
        for (DonacionDTO donacionDTO : donanteDTO.getDonaciones()) {
            procesarNuevaDonacionDTO(donanteId, donacionDTO);
        }
    }

    return nuevoPerfil;
}


public void procesarConfirmacionIncentivos(MensajeConfirmacionIncentivosDTO dto) {
    if (dto == null || dto.getIdSegmentadasIncluidos() == null || dto.getIdSegmentadasIncluidos().isEmpty()) {
        return;
    }

    PerfilDonante usuario = repo.buscarPorSegmentadasIds(dto.getIdSegmentadasIncluidos()).orElse(null);
    if (usuario == null) {
        return;
    }

    usuario.procesarDonacionConfirmada(dto);
    verificarYCompletarMision(usuario);
    //verificarSubidaCategoria(usuario);
    repo.guardar(usuario);
}

@Transactional
public void actualizarPerfilDesdeDTO(Long donanteId, DonanteDTO perfilActualizado) {
    PerfilDonante perfil = obtenerPerfil(donanteId);
    if (perfil == null || perfilActualizado == null) {
        return;
    }

    MedioContacto medioActualizado = null;
    MedioContactoDTO medioDTO = perfilActualizado.getContactoPredeterminado();
    if (medioDTO != null) {
        medioActualizado = new MedioContacto(
                null, // Dejar null para que JPA genere/actualice sin conflicto de ID
                medioDTO.getTipo(),
                medioDTO.getCorreo(),
                medioDTO.getTelefono()
        );
    }

    DatosDonante datos = perfil.getDatosDonante() != null ? perfil.getDatosDonante() : new DatosDonante();
    datos.setNombre(perfilActualizado.getNombre());
    datos.setDonaciones(perfilActualizado.getDonaciones());
    datos.setContactoPredeterminado(medioActualizado);

    perfil.setDatosDonante(datos);
    perfil.cargarDatos();

    // Procesar las donaciones incluidas en el DonanteDTO (evita duplicados internamente en ProgresoMision)
    if (perfilActualizado.getDonaciones() != null) {
        for (DonacionDTO donacionDTO : perfilActualizado.getDonaciones()) {
            procesarNuevaDonacionDTO(donanteId, donacionDTO);
        }
    }

    guardarPerfil(perfil);
}

private void notificarEvento(PerfilDonante perfil, String eventoOrigen, String asunto, String cuerpo) {
    if (perfil == null) return;

    MedioContacto contacto = perfil.getContactoPredeterminado();
    if (contacto == null && perfil.getDatosDonante() != null) {
        contacto = perfil.getDatosDonante().getContactoPredeterminado();
    }
    // Si el perfil no tiene medio de contacto cargado (ej. alta solo con ID), no rompemos la transacción
    if (contacto == null || contacto.getTipo() == null) {
        return;
    }

    String nombre = perfil.getNombre() != null ? perfil.getNombre() : "Donante #" + perfil.getDonanteID();
    String telefono = contacto.getTelefono() != null ? contacto.getTelefono() : "";
    String correo = contacto.getCorreo() != null ? contacto.getCorreo() : "";

    Map<String, Object> destinatario = new HashMap<>();
    destinatario.put("nombre", nombre);
    destinatario.put("telefono", telefono);
    destinatario.put("email", correo);
    destinatario.put("whatsapp", telefono);

    Map<String, Object> payload = new HashMap<>();
    payload.put("medioNotificacion", contacto.getTipo().name());
    payload.put("asunto", asunto);
    payload.put("cuerpo", cuerpo);
    payload.put("destinatario", destinatario);
    payload.put("eventoOrigen", eventoOrigen);

    try {
        restClientMensajes
                .post()
                .uri("/mensajes")
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    } catch (Exception e) {
        System.err.println("Error al enviar notificación (" + eventoOrigen + "): " + e.getMessage());
    }
}


}

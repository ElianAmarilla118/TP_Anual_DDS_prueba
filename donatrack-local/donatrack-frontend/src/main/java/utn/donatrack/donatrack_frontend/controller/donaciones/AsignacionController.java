package utn.donatrack.donatrack_frontend.controller.donaciones;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.response.DonacionAsignadaResponseDTO;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.response.EntidadBeneficiariaResponseDTO;
import utn.donatrack.donatrack_frontend.services.AsignacionService;
import utn.donatrack.donatrack_frontend.services.DonacionService;
import utn.donatrack.donatrack_frontend.services.EntidadService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/asignaciones")
@RequiredArgsConstructor
public class AsignacionController {

    private final AsignacionService asignacionService;
    private final DonacionService donacionService;
    private final EntidadService entidadService;

    @GetMapping("/nueva")
    public String vistaNuevaAsignacion(Model model) {
        try {
            List<EntidadBeneficiariaResponseDTO> entidades = entidadService.getAll();
            model.addAttribute("entidades", entidades != null ? entidades : List.of());
        } catch (Exception e) {
            model.addAttribute("entidades", List.of());
            model.addAttribute("error", "Error al cargar las entidades beneficiarias.");
        }
        return "asignaciones/formulario";
    }

    @PostMapping("/nueva")
    public String crearAsignacion(@RequestParam("idEntidad") Long idEntidad,
                                  @RequestParam("idNecesidad") Long idNecesidad,
                                  @RequestParam("idDonacionSegmentada") Long idDonacionSegmentada,
                                  RedirectAttributes redirectAttributes) {
        try {
            asignacionService.asignarDonacionANecesidad(idEntidad, idNecesidad, idDonacionSegmentada);
            redirectAttributes.addFlashAttribute("exito", "¡Donación asignada con éxito a la necesidad!");
            return "redirect:/asignaciones?idEntidad=" + idEntidad;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al realizar la asignación: " + e.getMessage());
            return "redirect:/asignaciones/nueva";
        }
    }

    @GetMapping("/agregar-segmentada")
    public String vistaAgregarSegmentada() {
        return "asignaciones/agregar-segmentada";
    }

    @PostMapping("/agregar-segmentada")
    public String agregarSegmentada(@RequestParam("idDonacionAsignada") Long idDonacionAsignada,
                                    @RequestParam("idDonacionSegmentada") Long idDonacionSegmentada,
                                    RedirectAttributes redirectAttributes) {
        try {
            asignacionService.agregarSegmentadaAAsignada(idDonacionAsignada, idDonacionSegmentada);
            redirectAttributes.addFlashAttribute("exito", "¡Donación segmentada agregada a la asignación existente!");
            return "redirect:/asignaciones";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al agregar la donación: " + e.getMessage());
            return "redirect:/asignaciones/agregar-segmentada";
        }
    }

    @GetMapping
    public String listarAsignadasPorEntidad(
            @RequestParam(value = "idEntidad", required = false) Long idEntidadParam,
            HttpSession session,
            Model model) {

        Object rolObj = (session != null) ? session.getAttribute("userRol") : null;
        boolean esAdmin = rolObj != null && rolObj.toString().contains("ADMIN");
        Long idEntidadFinal = null;

        if (esAdmin) {
            if (idEntidadParam != null) {
                idEntidadFinal = idEntidadParam;
                session.setAttribute("idEntidad", idEntidadFinal);
            } else if (session != null && session.getAttribute("idEntidad") != null) {
                idEntidadFinal = (Long) session.getAttribute("idEntidad");
            }

            try {
                List<EntidadBeneficiariaResponseDTO> todasLasEntidades = entidadService.getAll();
                model.addAttribute("entidades", todasLasEntidades != null ? todasLasEntidades : List.of());
            } catch (Exception e) {
                model.addAttribute("entidades", List.of());
                model.addAttribute("error", "Error al conectar con el servicio de entidades.");
            }

        } else {
            String email = (session != null) ? (String) session.getAttribute("userEmail") : null;
            if (email != null) {
                try {
                    EntidadBeneficiariaResponseDTO miEntidad = entidadService.getByEmail(email);
                    if (miEntidad != null) {
                        idEntidadFinal = miEntidad.getId();
                        session.setAttribute("idEntidad", idEntidadFinal);
                        model.addAttribute("entidades", List.of(miEntidad));
                    }
                } catch (Exception e) {
                    model.addAttribute("error", "Error al obtener datos de tu entidad.");
                }
            }
        }

        List<DonacionAsignadaResponseDTO> asignadas = List.of();
        if (idEntidadFinal != null) {
            try {
                asignadas = donacionService.getAsignadasPorEntidad(idEntidadFinal);
            } catch (Exception e) {
                model.addAttribute("error", "Error al obtener asignaciones de la entidad seleccionada.");
            }
            model.addAttribute("idEntidadSeleccionada", idEntidadFinal);
        }

        model.addAttribute("asignaciones", asignadas != null ? asignadas : List.of());
        return "donaciones/asignadas";
    }
}
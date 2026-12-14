package utn.donatrack.donatrack_frontend.controller.donaciones;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.request.EstadoDonacionRequestDTO;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.request.TipoEstadoDonacion;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.response.DonacionSegmentadaResponseDTO;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.response.DonanteResponseDTO;
import utn.donatrack.donatrack_frontend.services.DonacionService;
import utn.donatrack.donatrack_frontend.services.DonanteService;

import java.util.List;

@Controller
@RequestMapping("/donaciones")
@RequiredArgsConstructor
public class DonacionSegmentadaController {

    private final DonanteService donanteService;
    private final DonacionService donacionService;

    @GetMapping("/segmentadas")
    public String listarSegmentadas(
            @RequestParam(value = "idDonante", required = false) Long idDonante,
            @RequestParam(value = "categoria", required = false) String categoria,
            @RequestParam(value = "subcategoria", required = false) String subcategoria,
            @RequestParam(value = "estado", required = false) String estado,
            HttpSession session,
            Model model) {

        if (idDonante != null) {
            session.setAttribute("idDonante", idDonante);
        } else if (session != null && session.getAttribute("idDonante") != null) {
            idDonante = (Long) session.getAttribute("idDonante");
        } else {
            String email = (session != null) ? (String) session.getAttribute("userEmail") : null;
            if (email != null) {
                try {
                    DonanteResponseDTO donante = donanteService.getByEmail(email);
                    if (donante != null) {
                        idDonante = donante.getId();
                        session.setAttribute("idDonante", idDonante);
                    }
                } catch (Exception e) {}
            }
        }

        List<DonacionSegmentadaResponseDTO> segmentadas = List.of();
        try {
            segmentadas = donacionService.getSegmentadasGraphQL(idDonante, categoria, subcategoria, estado);
        } catch (Exception e) {
            segmentadas = List.of();
        }

        segmentadas = (segmentadas != null) ? segmentadas : List.of();
        model.addAttribute("segmentadas", segmentadas);
        model.addAttribute("idDonanteSeleccionado", idDonante);
        model.addAttribute("categoriaSeleccionada", categoria);
        model.addAttribute("subcategoriaSeleccionada", subcategoria);
        model.addAttribute("estadoSeleccionado", estado);

        return "donaciones/segmentadas";
    }

    @GetMapping("/vencidas")
    public String formularioMarcarVencida(
            @RequestParam(value = "idDonante", required = false) Long idDonante,
            @RequestParam(value = "idDonacion", required = false) Long idDonacion,
            @RequestParam("idSegmentada") Long idSegmentada,
            Model model) {

        EstadoDonacionRequestDTO estadoDTO = new EstadoDonacionRequestDTO();
        estadoDTO.setTipoEstado(TipoEstadoDonacion.VENCIDA);

        model.addAttribute("estadoRequest", estadoDTO);
        model.addAttribute("idDonante", idDonante);
        model.addAttribute("idDonacion", idDonacion);
        model.addAttribute("idSegmentada", idSegmentada);

        return "donaciones/vencida-form";
    }

    @PostMapping("/vencidas")
    public String registrarEstadoVencido(
            @RequestParam("idDonante") Long idDonante,
            @RequestParam("idDonacion") Long idDonacion,
            @RequestParam("idSegmentada") Long idSegmentada,
            @ModelAttribute("estadoRequest") EstadoDonacionRequestDTO estadoDTO,
            RedirectAttributes redirectAttributes) {

        try {
            estadoDTO.setTipoEstado(TipoEstadoDonacion.VENCIDA);
            donacionService.actualizarEstadoSegmentada(idDonante, idDonacion, idSegmentada, estadoDTO);
            redirectAttributes.addFlashAttribute("exito", "Donación segmentada marcada como vencida.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar estado vencido: " + e.getMessage());
        }

        return "redirect:/donaciones/segmentadas?idDonante=" + idDonante;
    }
}
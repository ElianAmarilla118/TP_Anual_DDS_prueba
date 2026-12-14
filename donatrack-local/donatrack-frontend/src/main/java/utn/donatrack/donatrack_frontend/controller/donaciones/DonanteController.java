package utn.donatrack.donatrack_frontend.controller.donaciones;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.request.*;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.response.DonanteResponseDTO;
import utn.donatrack.donatrack_frontend.services.DonanteService;
import utn.donatrack.donatrack_frontend.services.KeycloakAdminService;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/donantes")
@RequiredArgsConstructor
public class DonanteController {

    private final KeycloakAdminService keycloakAdminService;
    private final DonanteService donanteService;

    @GetMapping
    public String listar(Model model) {
        try {
            List<DonanteResponseDTO> donantes = donanteService.getAll();
            model.addAttribute("donantes", donantes != null ? donantes : List.of());
        } catch (Exception e) {
            model.addAttribute("error", "Error al conectar con el servicio de donantes: " + e.getMessage());
            model.addAttribute("donantes", List.of());
        }
        return "donantes/lista";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(
            @RequestParam(value = "tipo", defaultValue = "HUMANA") String tipo,
            Model model) {

        DonanteRequestDTO donanteDTO = crearDonanteDTOBase(tipo);
        model.addAttribute("donante", donanteDTO);
        model.addAttribute("tipoActual", tipo);
        return "donantes/formulario";
    }

    @PostMapping("/nuevo")
    public String guardarDonante(
            @ModelAttribute("donante") DonanteRequestDTO donanteDTO,
            @RequestParam("email") String email,
            @RequestParam(value = "password", required = false) String password,
            RedirectAttributes redirectAttributes) {
        try {
            donanteDTO.setCorreoUsuario(email);
            donanteService.create(donanteDTO);

            if (password != null && !password.isBlank()) {
                keycloakAdminService.crearUsuarioEnKeycloak(email, password, "DONANTE");
            }

            redirectAttributes.addFlashAttribute("exito", "¡Donante y usuario creados con éxito!");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar donante: " + e.getMessage());
            return "redirect:/donantes/nuevo";
        }
    }

    @PostMapping("/nuevo/admin")
    public String guardarDonanteByAdmin(
            @ModelAttribute("donante") DonanteRequestDTO donanteDTO,
            @RequestParam("email") String email,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            donanteDTO.setCorreoUsuario(email);
            donanteService.createByAdmin(donanteDTO, email);
            redirectAttributes.addFlashAttribute("exito", "Donante registrado por administrador con éxito.");
            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error inesperado: " + e.getMessage());
            return "redirect:/donantes/nuevo";
        }
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("id") Long id,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        try {
            String email = (String) session.getAttribute("email");
            keycloakAdminService.eliminarUsuarioEnKeycloak(email);
            donanteService.delete(id);
            redirectAttributes.addFlashAttribute("exito", "Donante eliminado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar donante: " + e.getMessage());
        }
        return "redirect:/donantes";
    }

    @GetMapping("/importador")
    public String vistaImportar() {
        return "donantes/importar";
    }

    @PostMapping("/importador")
    public String importarCSV(@RequestParam("archivo") MultipartFile archivo, RedirectAttributes redirectAttributes) {
        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("archivo", archivo.getResource());
            donanteService.importarMasivoCsv(body);
            redirectAttributes.addFlashAttribute("exito", "¡Archivo CSV importado con éxito!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al procesar archivo CSV: " + e.getMessage());
        }
        return "redirect:/donantes/importador";
    }

    private DonanteRequestDTO crearDonanteDTOBase(String tipo) {
        DonanteRequestDTO donanteDTO = new DonanteRequestDTO();
        PersonaRequestDTO personaDTO = new PersonaRequestDTO();
        personaDTO.setTipo(tipo);
        donanteDTO.setPersona(personaDTO);
        DireccionRequestDTO direccionDTO = new DireccionRequestDTO();
        DocumentoRequestDTO documentoDTO = new DocumentoRequestDTO();
        personaDTO.setDireccion(direccionDTO);
        personaDTO.setDocumento(documentoDTO);
        MedioContactoRequestDTO contactoDTO = new MedioContactoRequestDTO();
        contactoDTO.setEsPredeterminado(true);
        contactoDTO.setTipo(MedioNotificacion.EMAIL);
        donanteDTO.setMediosDeContacto(new ArrayList<>(List.of(contactoDTO)));
        return donanteDTO;
    }
}
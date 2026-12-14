package  utn.donatrack.donatrack_frontend.client.dto.donaciones.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DonanteRequestDTO {
    private List<DonacionRequestDTO> donaciones = new ArrayList<>();
    private PersonaRequestDTO persona;
    private String correoUsuario;
    private List<MedioContactoRequestDTO> mediosDeContacto = new ArrayList<>();

}

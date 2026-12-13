package ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.DTO.Integracion;

import ar.edu.utn.ba.dsi.g10.servicio_incentivos.Model.Perfil.DonacionImportada;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Component
public class DonacionMapper {

   public DonacionImportada aDonacionImportada(Long donanteId, DonacionDTO dto) {
    if (dto == null) {
        return null;
    }

    DonacionImportada importada = new DonacionImportada();
    importada.setDonanteId(donanteId != null ? donanteId : 0L);
    importada.setDonacionId(dto.getId() != null ? dto.getId() : 0L);
    importada.setCantidadDonada(dto.getCantBienes() != null ? dto.getCantBienes() : 0);

    List<String> categorias = dto.getCategoriasIncluidas();
    importada.setCategoria(categorias != null ? categorias : List.of());
    importada.setSegmentadasIncluidas(dto.getSegmentadasIncluidas());

    if (dto.getFechaEntrada() != null) {
        LocalDate fecha = dto.getFechaEntrada().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        importada.setFechaDonacion(fecha);
    } else {
        importada.setFechaDonacion(LocalDate.now());
    }

    return importada;
}
}

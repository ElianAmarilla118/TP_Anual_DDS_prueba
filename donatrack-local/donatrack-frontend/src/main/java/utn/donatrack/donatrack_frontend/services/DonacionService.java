package utn.donatrack.donatrack_frontend.services;

import lombok.RequiredArgsConstructor;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.request.DonacionRequestDTO;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.request.EstadoDonacionRequestDTO;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.response.DonacionAsignadaResponseDTO;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.response.DonacionResponseDTO;
import utn.donatrack.donatrack_frontend.client.dto.donaciones.response.DonacionSegmentadaResponseDTO;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DonacionService {

    private final RestClient donacionesRestClient;

    public List<DonacionResponseDTO> getByDonante(Long idDonante) {
        return donacionesRestClient.get()
                .uri("/api/donantes/{idDonante}/donaciones", idDonante)
                .retrieve()
                .body(new ParameterizedTypeReference<List<DonacionResponseDTO>>() {});
    }

    public List<DonacionSegmentadaResponseDTO> getSegmentadasByDonante(Long idDonante) {
        return donacionesRestClient.get()
                .uri("/api/donantes/{idDonante}/donaciones/segmentadas", idDonante)
                .retrieve()
                .body(new ParameterizedTypeReference<List<DonacionSegmentadaResponseDTO>>() {});
    }

    public List<DonacionAsignadaResponseDTO> getAsignadasPorEntidad(Long idDonante) {
        return donacionesRestClient.get()
                .uri("/api/entidadesBeneficiarias/{idEntidad}/donaciones-asignadas", idDonante)
                .retrieve()
                .body(new ParameterizedTypeReference<List<DonacionAsignadaResponseDTO>>() {});
    }

    public void actualizarEstadoSegmentada(Long idDonante, Long idDonacion, Long idSegmentada, EstadoDonacionRequestDTO estadoDTO) {
        donacionesRestClient.put()
                .uri("/api/donantes/{idDonante}/donaciones/{idDonacion}/segmentadas/{idSegmentada}", idDonante, idDonacion, idSegmentada)
                .body(estadoDTO)
                .retrieve()
                .toBodilessEntity();
    }

    public void create(Long idDonante, DonacionRequestDTO donacion) {
        donacionesRestClient.post()
                .uri("/api/donantes/{idDonante}/donaciones", idDonante)
                .body(donacion)
                .retrieve()
                .toBodilessEntity();
    }

    public void delete(Long idDonante, Long idDonacion) {
        donacionesRestClient.delete()
                .uri("/api/donantes/{idDonante}/donaciones/{idDonacion}", idDonante, idDonacion)
                .retrieve()
                .toBodilessEntity();
    }

    public List<DonacionSegmentadaResponseDTO> getSegmentadasGraphQL(Long idDonante, String categoria, String subcategoria, String estado) {
        StringBuilder argsBuilder = new StringBuilder();
        if (idDonante != null) {
            argsBuilder.append("idDonante: ").append(idDonante).append(", ");
        }
        if (categoria != null && !categoria.isBlank()) {
            argsBuilder.append("categoriaNombre: \"").append(categoria).append("\", ");
        }
        if (subcategoria != null && !subcategoria.isBlank()) {
            argsBuilder.append("subcategoriaNombre: \"").append(subcategoria).append("\", ");
        }
        if (estado != null && !estado.isBlank()) {
            argsBuilder.append("estado: ").append(estado).append(", ");
        }

        String args = argsBuilder.toString();
        if (!args.isEmpty()) {
            args = "(" + args.substring(0, args.length() - 2) + ")";
        }

        String query = """
        query {
            donacionesSegmentadas%s {
                id
                subcategoria {
                    nombre
                    categoria {
                        nombre
                    }
                }
                bien {
                    descripcion
                    cantidadActual
                    unidad
                }
                estadoActual {
                    tipoEstado
                }
            }
        }
        """.formatted(args);

        Map<String, String> requestBody = Map.of("query", query);

        // 3. Petición POST al endpoint /graphql del backend
        Map<String, Object> response = donacionesRestClient.post()
                .uri("/graphql")
                .body(requestBody)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});


        List<DonacionSegmentadaResponseDTO> resultado = new ArrayList<>();
        if (response != null && response.containsKey("data")) {
            Map<String, Object> data = (Map<String, Object>) response.get("data");
            List<Map<String, Object>> listMap = (List<Map<String, Object>>) data.get("donacionesSegmentadas");

            if (listMap != null) {
                for (Map<String, Object> item : listMap) {
                    DonacionSegmentadaResponseDTO dto = new DonacionSegmentadaResponseDTO();
                    if (item.get("id") != null) {
                        dto.setIdSegmentada(Long.valueOf(item.get("id").toString()));
                    }

                    Map<String, Object> subcatMap = (Map<String, Object>) item.get("subcategoria");
                    if (subcatMap != null) {
                        dto.setSubcategoria((String) subcatMap.get("nombre"));
                        Map<String, Object> catMap = (Map<String, Object>) subcatMap.get("categoria");
                        if (catMap != null) {
                            dto.setCategoria((String) catMap.get("nombre"));
                        }
                    }

                    Map<String, Object> bienMap = (Map<String, Object>) item.get("bien");
                    if (bienMap != null) {
                        if (bienMap.get("cantidadActual") != null) {
                            dto.setCantidadActual((Integer) bienMap.get("cantidadActual"));
                        }
                        if (bienMap.get("unidad") != null) {
                            dto.setUnidad((String) bienMap.get("unidad"));
                        }
                    }

                    Map<String, Object> estadoMap = (Map<String, Object>) item.get("estadoActual");
                    if (estadoMap != null) {
                        dto.setEstadoActual((String) estadoMap.get("tipoEstado"));
                    }

                    resultado.add(dto);
                }
            }
        }
        return resultado;
    }
}
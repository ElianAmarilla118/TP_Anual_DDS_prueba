package com.grupo10.servicio_donaciones.Services.KeyclockService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class KeycloakAdminService {

    private final ConcurrentHashMap<String, Map<String, Object>> roleCache = new ConcurrentHashMap<>();

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${keycloak.server-url:http://localhost:8080}")
    private String keycloakServerUrl;

    @Value("${keycloak.realm:donatrack}")
    private String realm;

    @Value("${keycloak.admin.client-id:admin-cli}")
    private String adminClientId;

    @Value("${keycloak.admin.username:admin}")
    private String adminUsername;

    @Value("${keycloak.admin.password:admin}")
    private String adminPassword;

    public String obtenerAdminToken() {
        String tokenUrl = keycloakServerUrl + "/realms/master/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", adminClientId);
        body.add("grant_type", "password");
        body.add("username", adminUsername);
        body.add("password", adminPassword);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, request, Map.class);

        return (String) response.getBody().get("access_token");
    }

    public void crearUsuarioEnKeycloak(String email, String password, String rol, String adminToken) {
        String usersUrl = keycloakServerUrl + "/admin/realms/" + realm + "/users";

        Map<String, Object> userJson = new HashMap<>();
        userJson.put("username", email);
        userJson.put("email", email);
        userJson.put("enabled", true);
        userJson.put("emailVerified", true);

        Map<String, Object> credential = new HashMap<>();
        credential.put("type", "password");
        credential.put("value", password);
        credential.put("temporary", true);
        userJson.put("credentials", List.of(credential));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(adminToken);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(userJson, headers);

        // 1. Crear usuario en Keycloak (Devuelve 201 Created)
        ResponseEntity<String> response = restTemplate.postForEntity(usersUrl, request, String.class);

        // 2. Extraer el userId directamente del Header Location (Evita la llamada GET de búsqueda)
        URI location = response.getHeaders().getLocation();
        if (location != null) {
            String path = location.getPath();
            String userId = path.substring(path.lastIndexOf('/') + 1);

            // 3. Asignar rol usando el userId
            asignarRolAUsuarioPorId(userId, rol, adminToken);
        }
    }

    private void asignarRolAUsuarioPorId(String userId, String nombreRol, String adminToken) {
        try {
            String rolLimpio = nombreRol.replace("ROLE_", "");

            // Se obtiene del cache o se consulta a Keycloak UNA SOLA VEZ
            Map<String, Object> roleMap = roleCache.computeIfAbsent(rolLimpio, key -> obtenerRolDeKeycloak(key, adminToken));

            if (roleMap == null) return;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(adminToken);

            String addRoleUrl = keycloakServerUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm";
            HttpEntity<List<Map<String, Object>>> addRoleRequest = new HttpEntity<>(List.of(roleMap), headers);

            restTemplate.postForEntity(addRoleUrl, addRoleRequest, String.class);
        } catch (Exception e) {
            System.err.println("No se pudo asignar el rol en Keycloak al usuario " + userId + ": " + e.getMessage());
        }
    }

    private Map<String, Object> obtenerRolDeKeycloak(String rolLimpio, String adminToken) {
        try {
            String getRoleUrl = keycloakServerUrl + "/admin/realms/" + realm + "/roles/" + rolLimpio;
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<Map> roleResponse = restTemplate.exchange(getRoleUrl, HttpMethod.GET, request, Map.class);
            return roleResponse.getBody();
        } catch (Exception e) {
            System.err.println("Error al obtener representación del rol " + rolLimpio + ": " + e.getMessage());
            return null;
        }
    }


    // SACAR ESTO DESPUES!!!
    public String borrarTodosLosUsuariosExceptoAdminYChofer() {
        AtomicInteger totalBorrados = new AtomicInteger(0);
        int borradosEnEstaPagina;

        do {
            // 💡 IMPORTANTE: Obtener el token en CADA iteración para que nunca expire (dura 60s)
            String adminToken = obtenerAdminToken();

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(adminToken);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Void> request = new HttpEntity<>(headers);

            String usersUrl = keycloakServerUrl + "/admin/realms/" + realm + "/users?max=200";

            ResponseEntity<List> response;
            try {
                response = restTemplate.exchange(usersUrl, HttpMethod.GET, request, List.class);
            } catch (Exception e) {
                System.out.println("Error al obtener lista de Keycloak: " + e.getMessage());
                break;
            }

            List<Map<String, Object>> usuarios = response.getBody();
            if (usuarios == null || usuarios.isEmpty()) {
                break;
            }

            List<Map<String, Object>> usuariosABorrar = usuarios.stream()
                    .filter(u -> {
                        String uname = (String) u.get("username");
                        String email = (String) u.get("email");
                        boolean esAdmin = "admin".equalsIgnoreCase(uname) || (email != null && email.toLowerCase().contains("admin"));
                        boolean esChofer = "chofer".equalsIgnoreCase(uname) || (email != null && email.toLowerCase().contains("chofer"));
                        return !esAdmin && !esChofer;
                    })
                    .toList();

            borradosEnEstaPagina = usuariosABorrar.size();

            if (borradosEnEstaPagina > 0) {
                // Usamos 5 hilos en paralelo para no colapsar la RAM de Keycloak en Render (evita el 503)
                ExecutorService executor = Executors.newFixedThreadPool(5);

                List<CompletableFuture<Void>> futures = usuariosABorrar.stream()
                        .map(usuario -> CompletableFuture.runAsync(() -> {
                            String id = (String) usuario.get("id");
                            String deleteUrl = keycloakServerUrl + "/admin/realms/" + realm + "/users/" + id;
                            try {
                                restTemplate.exchange(deleteUrl, HttpMethod.DELETE, request, Void.class);
                                totalBorrados.incrementAndGet();
                            } catch (Exception ignored) {
                            }
                        }, executor))
                        .toList();

                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
                executor.shutdown();
            }

        } while (borradosEnEstaPagina > 0);

        return "¡Limpieza total completada! Se eliminaron " + totalBorrados.get() + " usuarios. Solo quedaron 'admin' y 'chofer'.";
    }
}
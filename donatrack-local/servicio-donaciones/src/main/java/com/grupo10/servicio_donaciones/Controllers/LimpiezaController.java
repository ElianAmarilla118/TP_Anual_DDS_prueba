package com.grupo10.servicio_donaciones.Controllers;

import com.grupo10.servicio_donaciones.Services.KeyclockService.KeycloakAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dev")
@RequiredArgsConstructor
public class LimpiezaController {

    private final KeycloakAdminService keycloakAdminService;

    @PostMapping("/limpiar-keycloak")
    public ResponseEntity<String> limpiarKeycloak() {
        String resultado = keycloakAdminService.borrarTodosLosUsuariosExceptoAdminYChofer();
        return ResponseEntity.ok(resultado);
    }
}
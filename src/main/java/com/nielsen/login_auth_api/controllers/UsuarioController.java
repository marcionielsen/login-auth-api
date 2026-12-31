package com.nielsen.login_auth_api.controllers;

import com.nielsen.login_auth_api.model.dtos.UsuarioResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/usuario")
public class UsuarioController {

    @GetMapping
    public ResponseEntity<UsuarioResponseDTO> getUsuario() {

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String  dataHora = LocalDateTime.ofInstant(Instant.now(), ZoneId.of("GMT-3")).format(dtf);

        UsuarioResponseDTO usuarioResponseDTO = UsuarioResponseDTO.builder()
                .dataHora(dataHora)
                .statusCode(HttpStatus.OK)
                .message("Login acessado com sucesso!")
                .build();

        return ResponseEntity.ok(usuarioResponseDTO);
    }
}

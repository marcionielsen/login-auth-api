package com.nielsen.login_auth_api.controllers;

import com.nielsen.login_auth_api.infra.security.TokenService;
import com.nielsen.login_auth_api.model.dtos.*;
import com.nielsen.login_auth_api.model.entities.Usuario;import com.nielsen.login_auth_api.services.UsuarioServices;
import com.nielsen.login_auth_api.services.utils.LocalDateTimeUtils;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UsuarioServices usuarioService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid LoginRequestDTO body) {

        UsuarioDTO usuarioDTO = this.usuarioService.findByEmail(body.email());

        String dataHora = LocalDateTimeUtils.localDateTimeNowToString();

        if (usuarioDTO == null) {
            LoginResponseDTO loginResponseDTO = LoginResponseDTO.builder()
                    .nome(null)
                    .token(null)
                    .dataHora(dataHora)
                    .message("A conta vinculada ao e-mail informado não foi encontrada! Por favor, informe um outro e-mail válido!")
                    .statusCode(HttpStatus.NOT_FOUND)
                    .build();

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(loginResponseDTO);
        }

        var userNamePassword = new UsernamePasswordAuthenticationToken(body.email(), body.password());

        var auth = this.authenticationManager.authenticate(userNamePassword);

        if (auth.isAuthenticated()) {
            Object principal = auth.getPrincipal();
            assert principal != null;
            String token = tokenService.generateToken(((Usuario) principal).getEmail());
            return ResponseEntity.ok(LoginResponseDTO.builder()
                    .message("Usuário logado com sucesso!")
                    .statusCode(HttpStatus.OK)
                    .dataHora(dataHora)
                    .nome(usuarioDTO.nome())
                    .token(token)
                    .build());
        }

        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponseDTO> register(@RequestBody @Valid RegisterRequestDTO body) {

        String dataHora = LocalDateTimeUtils.localDateTimeNowToString();

        UsuarioDTO usuarioDTO = this.usuarioService.findByEmail(body.email());

        if (usuarioDTO != null) {
            return ResponseEntity
                    .status(HttpStatus.EXPECTATION_FAILED)
                    .body(LoginResponseDTO.builder()
                            .message("Já existe um conta de usuário vinculada ao e-mail informado! Por favor, faça login ou informe outro e-mail.")
                            .dataHora(dataHora)
                            .nome(usuarioDTO.nome())
                            .token(null)
                            .statusCode(HttpStatus.EXPECTATION_FAILED)
                            .build());
        } else {

            UsuarioDTO usuarioNovoDTO = this.usuarioService.registrarUsuario(body);

            String token = tokenService.generateToken(usuarioNovoDTO.email());

            return ResponseEntity.ok(LoginResponseDTO.builder()
                    .message("Conta criada com sucesso!")
                    .statusCode(HttpStatus.OK)
                    .dataHora(dataHora)
                    .nome(usuarioNovoDTO.nome())
                    .token(token)
                    .build());
        }

    }

}

package com.nielsen.login_auth_api.services;

import com.nielsen.login_auth_api.model.dtos.CriarUsuarioRequestDTO;
import com.nielsen.login_auth_api.model.enums.UsuarioRoles;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SeedApplicationRunner implements ApplicationRunner {

    private final UsuarioServices usuarioServices;

    public SeedApplicationRunner(UsuarioServices usuarioServices) {
        this.usuarioServices = usuarioServices;
    }

    @Override
    public void run(ApplicationArguments args) {

        CriarUsuarioRequestDTO usuarioNovo = CriarUsuarioRequestDTO.builder()
                .nome("Marcio")
                .email("marcio.nielsen@gmail.com")
                .password("12345678")
                .role(UsuarioRoles.ADMIN)
                .build();

        if (usuarioServices.findByEmail(usuarioNovo.email()) == null) {
            usuarioServices.criarUsuario(usuarioNovo);
            log.info("Registro inicial criado com sucesso!");
        } else {
            log.info("Registro inicial já existe.");
        }

    }
}

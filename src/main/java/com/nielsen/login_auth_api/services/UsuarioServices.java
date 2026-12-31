package com.nielsen.login_auth_api.services;

import com.nielsen.login_auth_api.model.dtos.CriarUsuarioRequestDTO;
import com.nielsen.login_auth_api.model.dtos.RegisterRequestDTO;
import com.nielsen.login_auth_api.model.dtos.UsuarioDTO;
import com.nielsen.login_auth_api.model.entities.Usuario;
import com.nielsen.login_auth_api.model.enums.UsuarioRoles;
import com.nielsen.login_auth_api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UsuarioServices {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    public UsuarioDTO findByEmail(String email) throws RuntimeException {

        return this.usuarioRepository.findByEmail(email)
                .map(usuario -> UsuarioDTO.builder()
                        .id(usuario.getId())
                        .nome(usuario.getNome())
                        .email(usuario.getEmail())
                        .password(usuario.getPassword())
                        .dataCriacao(usuario.getDataCriacao())
                        .dataUltimaAtualizacao(usuario.getDataUltimaAtualizacao())
                        .build()
                )
                .orElse(null);
    }

    public Usuario findUsuarioByEmail(String email) throws RuntimeException {

        return this.usuarioRepository.findByEmail(email).orElse(null);
    }

    public UsuarioDTO registrarUsuario(RegisterRequestDTO body) {

        LocalDateTime dataCriacao = LocalDateTime.now();

        Usuario usuario = Usuario.builder()
                .nome(body.nome())
                .email(body.email())
                .password(this.passwordEncoder.encode(body.password()))
                .dataCriacao(dataCriacao)
                .dataUltimaAtualizacao(dataCriacao)
                .Ativo(true)
                .role(UsuarioRoles.USER)
                .dataExpiracaoSenha(dataCriacao.plusDays(30))
                .build();

        return this.salvarUsuario(usuario);
    }

    public UsuarioDTO criarUsuario(CriarUsuarioRequestDTO body) {

        LocalDateTime dataCriacao = LocalDateTime.now();

        Usuario usuario = Usuario.builder()
                .nome(body.nome())
                .email(body.email())
                .password(this.passwordEncoder.encode(body.password()))
                .dataCriacao(dataCriacao)
                .dataUltimaAtualizacao(dataCriacao)
                .Ativo(true)
                .role(body.role())
                .dataExpiracaoSenha(dataCriacao.plusDays(30))
                .build();

        return this.salvarUsuario(usuario);
    }

    public UsuarioDTO salvarUsuario(Usuario usuario) {
        Usuario usuarioSalvo = this.usuarioRepository.save(usuario);

        return  UsuarioDTO.builder()
                .id(usuarioSalvo.getId())
                .nome(usuarioSalvo.getNome())
                .email(usuarioSalvo.getEmail())
                .password(usuarioSalvo.getPassword())
                .dataCriacao(usuarioSalvo.getDataCriacao())
                .dataUltimaAtualizacao(usuarioSalvo.getDataUltimaAtualizacao())
                .build();
    }
}

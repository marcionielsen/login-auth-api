package com.nielsen.login_auth_api.model.dtos;

import com.nielsen.login_auth_api.model.enums.UsuarioRoles;
import lombok.Builder;

@Builder
public record CriarUsuarioRequestDTO(String nome, String email, String password, UsuarioRoles role) {
}

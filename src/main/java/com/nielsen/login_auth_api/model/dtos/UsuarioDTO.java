package com.nielsen.login_auth_api.model.dtos;

import lombok.*;
import java.time.LocalDateTime;

@Builder
public record UsuarioDTO(String id, String nome, String email, String password,
                         LocalDateTime dataCriacao, LocalDateTime dataUltimaAtualizacao) {
}

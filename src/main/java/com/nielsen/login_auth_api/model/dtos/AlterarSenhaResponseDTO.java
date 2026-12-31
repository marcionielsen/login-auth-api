package com.nielsen.login_auth_api.model.dtos;

import lombok.Builder;

@Builder
public record AlterarSenhaResponseDTO(String email, String message) {
}

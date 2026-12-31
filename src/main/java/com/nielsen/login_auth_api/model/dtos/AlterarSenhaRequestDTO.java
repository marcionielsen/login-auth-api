package com.nielsen.login_auth_api.model.dtos;

import lombok.Builder;

@Builder
public record AlterarSenhaRequestDTO(String email, Long otp, String senhaNova, String senhaNovaConfirmada) {
}

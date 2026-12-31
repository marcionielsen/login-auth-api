package com.nielsen.login_auth_api.model.dtos;

import lombok.Builder;

@Builder
public record VerificarOtpRequestDTO(String email, String otp) {
}

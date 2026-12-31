package com.nielsen.login_auth_api.model.dtos;

import lombok.Builder;

@Builder
public record VerificarOtpResponseDTO(String email, String otp, String message) {
}

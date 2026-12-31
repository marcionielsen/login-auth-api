package com.nielsen.login_auth_api.model.dtos;

import lombok.Builder;

@Builder
public record MailBody(String addressTo, String subject, String textMessage) {
}

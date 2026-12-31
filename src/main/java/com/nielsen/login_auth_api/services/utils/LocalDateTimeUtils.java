package com.nielsen.login_auth_api.services.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LocalDateTimeUtils {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public static String localDateTimeNowToString() {

        return LocalDateTime.now().format(DATE_TIME_FORMATTER);
    }
}

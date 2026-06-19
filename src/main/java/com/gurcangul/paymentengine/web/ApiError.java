package com.gurcangul.paymentengine.web;

import java.time.Instant;

/**
 * Hata yanıtları için ortak gövde.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String code,
        String message
) {

    public static ApiError of(int status, String code, String message) {
        return new ApiError(Instant.now(), status, code, message);
    }
}

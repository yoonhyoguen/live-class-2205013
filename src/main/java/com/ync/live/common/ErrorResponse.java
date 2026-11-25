package com.ync.live.common;

public record ErrorResponse(int status, String code, String message) {
}

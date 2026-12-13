package com.hostelhub.dto;

public record LoginResponse(String token, AuthUserResponse user) {
}

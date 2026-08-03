package com.encodev.reservaswavu.usuario.dto;

public record LoginResponse(
        String token,
        String email,
        String rol
) {}

package io.github.ezequiellima10.customerservice.user.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UserResponseDTO (

        Long id,
        String username,
        String email,
        LocalDateTime createdAt ){}

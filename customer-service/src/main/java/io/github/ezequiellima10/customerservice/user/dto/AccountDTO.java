package io.github.ezequiellima10.customerservice.user.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record AccountDTO(


        Long id,
        BigDecimal balance,
        Long holderId,
        String alias,
        String accountType,
        LocalDateTime createdAt,
        BigDecimal overdraftLimit,
        boolean active
) {

}


package io.github.ezequiellima10.customerservice.shared.dto;


import java.util.List;

public record ResponsePageDTO<T>(

        List<T> dtos,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages) {
}

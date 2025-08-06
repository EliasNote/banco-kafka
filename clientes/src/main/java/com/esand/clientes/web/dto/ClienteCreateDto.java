package com.esand.clientes.web.dto;

public record ClienteCreateDto(
        String nome,
        String cpf,
        String email
) {
}

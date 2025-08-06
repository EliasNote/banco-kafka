package com.esand.contas.web.dto;

public record CreateDepositoDto(
        Long contaId,
        String cpf,
        Double valor
) {
}

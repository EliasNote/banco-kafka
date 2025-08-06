package com.esand.contas.web.dto;

public record CreateTransferenciaDto(
        Long contaPagadoraId,
        Long contaRecebedoraId,
        String cpf,
        Double valor
) {
}

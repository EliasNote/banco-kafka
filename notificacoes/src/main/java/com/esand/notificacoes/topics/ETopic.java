package com.esand.notificacoes.topics;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ETopic {
    ORQUESTRADOR("orquestrador"),
    ORQUESTRADOR_FAIL("orquestrador-fail"),
    CLIENTES_FAIL("clientes-fail"),
    CONTAS("contas"),
    CONTAS_FAIL("contas-fail"),
    NOTIFICACOES("notificacoes"),
    NOTIFICACOES_FAIL("notificacoes-fail"),
    FINALIZAR("finalizado"),
    FINALIZAR_FAIL("finalizar-fail");

    private final String topic;
}

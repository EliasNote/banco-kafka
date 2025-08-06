package com.esand.notificacoes.entity;

import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.esand.notificacoes.topics.ETopic.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Saga {
    private String id;
    private OPERACAO operacao;
    private String cpf;
    private String email;
    private Instant inicio;
    private Instant fim;
    @Builder.Default
    private List<Passo> passos = new ArrayList<>();
    private String statusFinal;

    @Getter
    @AllArgsConstructor
    public enum OPERACAO {
        CRIAR_CONTA("criar-conta"),
        TRANSFERENCIA("transferencia"),
        DEPOSITO("deposito");

        private final String operacao;
    }

    @Builder
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Passo {
        NOME nome;
        String status;
        Instant timestamp;

        @Getter
        @AllArgsConstructor
        public enum NOME {
            CLIENTE(CONTAS.getTopic()),
            CLIENTE_FAIL(FINALIZAR_FAIL.getTopic()),
            CONTA(NOTIFICACOES.getTopic()),
            CONTA_FAIL(CLIENTES_FAIL.getTopic()),
            TRANSACAO(NOTIFICACOES.getTopic()),
            NOTIFICACAO(FINALIZAR.getTopic()),
            NOTIFICACAO_FAIL(FINALIZAR_FAIL.getTopic());

            private final String topic;
        }
    }
}
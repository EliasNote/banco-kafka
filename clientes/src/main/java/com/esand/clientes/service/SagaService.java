package com.esand.clientes.service;

import com.esand.clientes.entity.Saga;
import com.esand.clientes.producer.Producer;
import com.esand.clientes.topics.ETopic;
import com.esand.clientes.utils.JsonUtil;
import com.esand.clientes.web.dto.ClienteCreateDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class SagaService {

    private final Producer producer;
    private final JsonUtil jsonUtil;

    public void sendSaga(ClienteCreateDto dto, String status, ETopic topic) {
        Instant inicioTempo = Instant.now();

        Saga saga = Saga.builder()
                .operacao(Saga.OPERACAO.CRIAR_CONTA)
                .cpf(dto.cpf())
                .email(dto.email())
                .inicio(inicioTempo)
                .statusFinal("em andamento")
                .build();

        criarPasso(saga, status);

        producer.sendEvent(jsonUtil.toJson(saga), topic.getTopic());
    }

    public void criarPasso(Saga saga, String status) {
        saga.getPassos().add(
                Saga.Passo.builder()
                        .nome(status.equals("falha") ? Saga.Passo.NOME.CLIENTE_FAIL : Saga.Passo.NOME.CLIENTE)
                        .status(status)
                        .timestamp(Instant.now())
                        .build()
        );

    }

    public void criarFail(Saga saga) {
        criarPasso(saga, "falha");

        producer.sendEvent(jsonUtil.toJson(saga), ETopic.ORQUESTRADOR_FAIL.getTopic());
    }
}

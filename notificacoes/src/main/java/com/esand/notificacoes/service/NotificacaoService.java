package com.esand.notificacoes.service;

import com.esand.notificacoes.config.MailConfig;
import com.esand.notificacoes.entity.Saga;
import com.esand.notificacoes.producer.Producer;
import com.esand.notificacoes.topics.ETopic;
import com.esand.notificacoes.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class NotificacaoService {

    private final JsonUtil jsonUtil;
    private final Producer producer;
    private final MailConfig email;

    public void notificar(Saga saga) {
        try {
            email.sendEmail(saga.getEmail());
            criarPasso(saga, "sucesso");
            producer.sendEvent(jsonUtil.toJson(saga), ETopic.ORQUESTRADOR.getTopic());
        } catch (RuntimeException e) {
            criarPasso(saga, "falha");
            producer.sendEvent(jsonUtil.toJson(saga), ETopic.ORQUESTRADOR_FAIL.getTopic());
        }
    }

    private Saga criarPasso(Saga saga, String status) {
        saga.getPassos().add(
                Saga.Passo.builder()
                        .nome(status.equals("falha") ? Saga.Passo.NOME.NOTIFICACAO_FAIL : Saga.Passo.NOME.NOTIFICACAO)
                        .status(status)
                        .timestamp(Instant.now())
                        .build()
        );
        return saga;
    }




}

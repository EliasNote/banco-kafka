package com.esand.notificacoes.consumer;

import com.esand.notificacoes.service.NotificacaoService;
import com.esand.notificacoes.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class Consumer {

    private final JsonUtil jsonUtil;
    private final NotificacaoService notificacaoService;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.success}"
    )
    public void consumer(String payload) {
        log.info("Receiving event {} from start-saga topic", payload);
        var event = jsonUtil.toSaga(payload);
        notificacaoService.notificar(jsonUtil.toSaga(payload));
    }
}

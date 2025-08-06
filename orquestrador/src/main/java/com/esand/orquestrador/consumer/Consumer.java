package com.esand.orquestrador.consumer;

import com.esand.orquestrador.service.OrquestradorService;
import com.esand.orquestrador.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class Consumer {

    private final JsonUtil jsonUtil;
    private final OrquestradorService orquestradorService;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.success}"
    )
    public void consumer(String payload) {
        log.info("Receiving event {} from orquestrator success topic", payload);
        var event = jsonUtil.toSaga(payload);
        orquestradorService.verificar(event);
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.fail}"
    )
    public void consumerFail(String payload) {
        log.info("Receiving event {} from orquestrator fail topic", payload);
        var event = jsonUtil.toSaga(payload);
        orquestradorService.verificarFalha(event);
    }
}

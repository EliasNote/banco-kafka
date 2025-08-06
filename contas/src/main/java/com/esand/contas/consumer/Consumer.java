package com.esand.contas.consumer;

import com.esand.contas.service.ContaService;
import com.esand.contas.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class Consumer {

    private final JsonUtil jsonUtil;
    private final ContaService contaService;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.success}"
    )
    public void consumer(String payload) {
        log.info("Receiving event {} from start-saga topic", payload);
        var event = jsonUtil.toSaga(payload);
        contaService.cadastrar(event);
    }
}

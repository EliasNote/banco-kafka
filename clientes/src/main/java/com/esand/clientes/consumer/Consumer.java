package com.esand.clientes.consumer;

import com.esand.clientes.service.ClienteService;
import com.esand.clientes.service.SagaService;
import com.esand.clientes.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class Consumer {

    private final JsonUtil jsonUtil;
    private final ClienteService clienteService;
    private final SagaService sagaService;

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.fail}"
    )
    public void consumerFail(String payload) {
        log.info("Receiving event {} from orquestrator fail topic", payload);
        var event = jsonUtil.toSaga(payload);
        clienteService.deletarPorCpf(event.getCpf());
        sagaService.criarFail(event);
    }
}

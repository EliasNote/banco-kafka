package com.esand.orquestrador.service;

import com.esand.orquestrador.entity.Saga;
import com.esand.orquestrador.producer.Producer;
import com.esand.orquestrador.repository.OrquestradorRepository;
import com.esand.orquestrador.topics.ETopic;
import com.esand.orquestrador.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrquestradorService {

    private final Producer producer;
    private final JsonUtil jsonUtil;
    private final OrquestradorRepository orquestradorRepository;

    public void verificar(Saga saga) {
        List<Saga.Passo> passos = saga.getPassos();

        if (passos == null || passos.isEmpty()) {
            log.warn("Saga sem passos.");
            return;
        }

        String ultimoPasso = passos.getLast().getNome().getTopic();

        if (ultimoPasso.equals(ETopic.FINALIZAR.getTopic())) {
            finalizar(saga);
            return;
        }

        String passo = saga.getPassos().getLast().getNome().getTopic();

        producer.sendEvent(jsonUtil.toJson(saga), passo);
    }

    public void verificarFalha(Saga saga) {
        String passo = saga.getPassos().getLast().getNome().getTopic();

        if (passo.equals(ETopic.FINALIZAR_FAIL.getTopic())) {
            finalizar(saga);
            return;
        }

        producer.sendEvent(jsonUtil.toJson(saga), passo);
    }

    public void finalizar(Saga saga) {
        saga.setStatusFinal(saga.getPassos().getLast().getStatus().equals("sucesso") ? "sucesso" : "falha");
        saga.setFim(Instant.now());

        orquestradorRepository.save(saga);

        log.info("ARMAZENADO!");
    }
}

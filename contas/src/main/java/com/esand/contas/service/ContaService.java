package com.esand.contas.service;

import com.esand.contas.client.ClienteClient;
import com.esand.contas.entity.Conta;
import com.esand.contas.entity.Saga;
import com.esand.contas.producer.Producer;
import com.esand.contas.repository.ContaRepository;
import com.esand.contas.topics.ETopic;
import com.esand.contas.utils.JsonUtil;
import com.esand.contas.web.dto.CreateContaDto;
import com.esand.contas.web.dto.CreateDepositoDto;
import com.esand.contas.web.dto.CreateTransferenciaDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContaService {

    private final ContaRepository contaRepository;
    private final Producer producer;
    private final JsonUtil jsonUtil;
    private final ClienteClient clienteClient;

    public void cadastrar(Saga saga) {
        try {
            contaRepository.save(
                    Conta.builder()
                            .cpf(saga.getCpf())
                            .build()
            );

            criarPasso(saga, "sucesso");
            producer.sendEvent(jsonUtil.toJson(saga), ETopic.ORQUESTRADOR.getTopic());
        } catch (Exception e) {
            criarPasso(saga, "falha");
            producer.sendEvent(jsonUtil.toJson(saga), ETopic.ORQUESTRADOR_FAIL.getTopic());
        }
    }

    public Conta cadastrarClienteExistente(CreateContaDto dto) {
        var cliente = clienteClient.buscarClientePorCpf(dto.cpf());

        if (cliente == null) {
            throw new RuntimeException();
        }

        Instant inicioTempo = Instant.now();

        Saga saga = Saga.builder()
                .operacao(Saga.OPERACAO.CRIAR_CONTA)
                .cpf(dto.cpf())
                .email(cliente.getEmail())
                .inicio(inicioTempo)
                .statusFinal("em andamento")
                .build();

        try {
            Conta conta = contaRepository.save(
                    Conta.builder()
                            .cpf(dto.cpf())
                            .build()
            );

            criarPasso(saga, "sucesso");
            producer.sendEvent(jsonUtil.toJson(saga), ETopic.ORQUESTRADOR.getTopic());

            return conta;
        } catch (Exception e) {
            criarPasso(saga, "falha");
            producer.sendEvent(jsonUtil.toJson(saga), ETopic.ORQUESTRADOR_FAIL.getTopic());

            return null;
        }
    }

    private Saga criarPasso(Saga saga, String status) {
        saga.getPassos().add(
                Saga.Passo.builder()
                        .nome(status.equals("falha") ? Saga.Passo.NOME.CONTA_FAIL : Saga.Passo.NOME.CONTA)
                        .status(status)
                        .timestamp(Instant.now())
                        .build()
        );

        return saga;
    }

    public void depositar(CreateDepositoDto dto) {
        Conta conta = buscarPorId(dto.contaId());

        if (!conta.getCpf().equals(dto.cpf())) {
            throw new RuntimeException("Conta não encontrada");
        }

        conta.setSaldo(conta.getSaldo() + dto.valor());

        contaRepository.save(conta);

        Saga saga = Saga.builder()
                .operacao(Saga.OPERACAO.DEPOSITO)
                .cpf(dto.cpf())
                .passos(List.of(
                        Saga.Passo.builder()
                                .nome(Saga.Passo.NOME.TRANSACAO)
                                .status("sucesso")
                                .timestamp(Instant.now())
                                .build()))
                .statusFinal("em andamento")
                .build();

        producer.sendEvent(jsonUtil.toJson(saga), ETopic.ORQUESTRADOR.getTopic());
    }

    public Conta buscarPorId(Long id) {
        return contaRepository.findById(id).orElseThrow(() -> {
            throw new RuntimeException("Conta não encontrada");
        });
    }

    public void transferir(CreateTransferenciaDto dto) {
        Conta pagador = buscarPorId(dto.contaPagadoraId());

        if (!pagador.getCpf().equals(dto.cpf())) {
            throw new RuntimeException("CPF inválido");
        }

        Conta recebedor = buscarPorId(dto.contaRecebedoraId());

        pagador.setSaldo(pagador.getSaldo() - dto.valor());
        recebedor.setSaldo(recebedor.getSaldo() + dto.valor());

        contaRepository.saveAll(List.of(pagador, recebedor));

        Saga saga = Saga.builder()
                .operacao(Saga.OPERACAO.TRANSFERENCIA)
                .cpf(dto.cpf())
                .passos(List.of(
                        Saga.Passo.builder()
                                .nome(Saga.Passo.NOME.TRANSACAO)
                                .status("sucesso")
                                .timestamp(Instant.now())
                                .build()))
                .statusFinal("em andamento")
                .build();

        producer.sendEvent(jsonUtil.toJson(saga), ETopic.ORQUESTRADOR.getTopic());
    }

    public List<Conta> buscarPorCpf(String cpf) {
        return contaRepository.findByCpf(cpf).orElseThrow(() -> {
            throw new RuntimeException("Conta não encontrada");
        });
    }

    public void desativarAtivar(Long id) {
        Conta conta = buscarPorId(id);

        conta.setAtiva(!conta.isAtiva());

        contaRepository.save(conta);
    }
}

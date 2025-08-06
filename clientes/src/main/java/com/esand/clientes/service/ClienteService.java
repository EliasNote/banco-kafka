package com.esand.clientes.service;

import com.esand.clientes.entity.Cliente;
import com.esand.clientes.repository.ClienteRepository;
import com.esand.clientes.topics.ETopic;
import com.esand.clientes.web.dto.ClienteCreateDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final SagaService sagaService;

    public Cliente cadastrar(ClienteCreateDto dto) {
        try {
            Cliente cliente = clienteRepository.save(
                    Cliente.builder()
                            .nome(dto.nome())
                            .email(dto.email())
                            .cpf(dto.cpf())
                            .build());

            sagaService.sendSaga(dto, "sucesso", ETopic.ORQUESTRADOR);

            return cliente;
        } catch (Exception e) {
            sagaService.sendSaga(dto, "falha", ETopic.ORQUESTRADOR_FAIL);
        }

        return null;
    }

    public List<Cliente> buscarTodos() {
        return clienteRepository.findAll();
    }

    public Cliente buscarPorCpf(String cpf) {
        return clienteRepository.findByCpf(cpf);
    }

    public void deletarPorCpf(String cpf) {
        clienteRepository.deleteByCpf(cpf);
    }
}

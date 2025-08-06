package com.esand.contas.web.controller;

import com.esand.contas.entity.Conta;
import com.esand.contas.service.ContaService;
import com.esand.contas.web.dto.CreateContaDto;
import com.esand.contas.web.dto.CreateDepositoDto;
import com.esand.contas.web.dto.CreateTransferenciaDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contas")
@RequiredArgsConstructor
public class ContasController {

    private final ContaService contaService;

    @PostMapping("/cadastrar")
    public ResponseEntity<Conta> cadastrar(@RequestBody CreateContaDto dto) {
        return ResponseEntity.ok(contaService.cadastrarClienteExistente(dto));
    }

    @PatchMapping("/deposito")
    public ResponseEntity<Void> depositar(@RequestBody CreateDepositoDto dto) {
        contaService.depositar(dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cpf/{cpf}")
    public ResponseEntity<List<Conta>> buscarPorCpf(@PathVariable String cpf) {
        return ResponseEntity.ok(contaService.buscarPorCpf(cpf));
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<Conta> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(contaService.buscarPorId(id));
    }

    @PatchMapping("/transferir")
    public ResponseEntity<Void> transferir(@RequestBody CreateTransferenciaDto dto) {
        contaService.transferir(dto);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/desativar-ativar/{id}")
    public ResponseEntity<Void> desativarAtivar(@PathVariable Long id) {
        contaService.desativarAtivar(id);
        return ResponseEntity.noContent().build();
    }
 }

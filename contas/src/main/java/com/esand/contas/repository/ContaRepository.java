package com.esand.contas.repository;

import com.esand.contas.entity.Conta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContaRepository extends JpaRepository<Conta, Long> {
    Optional<List<Conta>> findByCpf(String cpf);
}

package com.esand.clientes.repository;

import com.esand.clientes.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    void deleteByCpf(String cpf);

    Cliente findByCpf(String cpf);
}

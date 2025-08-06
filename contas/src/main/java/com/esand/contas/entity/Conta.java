package com.esand.contas.entity;

import jakarta.persistence.*;
import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "conta_seq")
    @SequenceGenerator(name = "conta_seq", sequenceName = "conta_sequence", allocationSize = 1)
    private Long id;

    @Column(length = 11)
    private String cpf;

    @Builder.Default
    private double saldo = 0;

    @Builder.Default
    private boolean ativa = true;
}
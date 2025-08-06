package com.esand.orquestrador.repository;

import com.esand.orquestrador.entity.Saga;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OrquestradorRepository extends MongoRepository<Saga, String> {
}

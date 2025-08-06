package com.esand.orquestrador.utils;

import com.esand.orquestrador.entity.Saga;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class JsonUtil {

    private final ObjectMapper objectMapper;

    public String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception ex) {
            return "";
        }
    }

    public Saga toSaga(String json) {
        try {
            return objectMapper.readValue(json, Saga.class);
        } catch (Exception ex) {
            return null;
        }
    }
}

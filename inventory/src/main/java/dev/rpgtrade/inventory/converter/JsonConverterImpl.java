package dev.rpgtrade.inventory.converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class JsonConverterImpl implements JsonConverter{
    @Autowired ObjectMapper objectMapper;

    @Override
    public String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (RuntimeException runtimeException){
            throw new RuntimeException("ERRO DURANTE A CONVERSÃO");
        }
    }
}

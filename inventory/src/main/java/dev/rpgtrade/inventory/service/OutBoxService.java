package dev.rpgtrade.inventory.service;

import dev.rpgtrade.inventory.converter.JsonConverterImpl;
import dev.rpgtrade.inventory.converter.MessageRabitMQ;
import dev.rpgtrade.inventory.model.entities.OutBox;
import dev.rpgtrade.inventory.repositories.OutBoxRepository;
import dev.rpgtrade.inventory.state.OutBoxStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class OutBoxService {

    @Autowired MessageRabitMQ messageRabitMQ;
    @Autowired OutBoxRepository outBoxRepository;
    @Autowired JsonConverterImpl jsonConverter;

    @Transactional
    public void store(UUID sagaId, String destino, String routingKey, Object content, String type){
        var json = jsonConverter.toJson(content);
        OutBox outBox = new OutBox(sagaId, destino, routingKey);
        outBox.setPayload(json);
        outBox.setType(type);
        outBox.setStatus(OutBoxStatus.PUBLISHED);
        outBox.setPublished_at(Instant.now());
        outBoxRepository.save(outBox);
        messageRabitMQ.send(outBox.getDestino(), outBox.getRoutingKey(), outBox.getPayload(), outBox.getType());
    }
}

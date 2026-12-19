package dev.rpgtrade.player.service;

import dev.rpgtrade.player.converter.JsonConvertImpl;
import dev.rpgtrade.player.converter.MessageRabbitMQ;
import dev.rpgtrade.player.model.entities.OutBox;
import dev.rpgtrade.player.repositories.OutBoxRepository;
import dev.rpgtrade.player.state.OutBoxStatus;
import dev.rpgtrade.player.state.SagaStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OutBoxService {
    @Autowired OutBoxRepository outBoxRepository;
    @Autowired MessageRabbitMQ messageRabbitMQ;
    @Autowired JsonConvertImpl jsonConvert;

    @Transactional
    public void store(UUID sagaid, String destino, String rountingKey, Object content, String type){
        var json = jsonConvert.toJson(content);
        OutBox outBox = new OutBox(sagaid, destino, rountingKey, json);
        outBox.setType(type);
        outBoxRepository.save(outBox);
    }

    @Transactional
    public void store(UUID sagaId, String destino, String rountingKey, Object content, long coins, String type){
        var json = jsonConvert.toJson(content);
        OutBox outBox = new OutBox(sagaId, destino, rountingKey, json, coins, type);
        outBoxRepository.save(outBox);
    }


    @Transactional
    public void verificarPendencia(){

        List<OutBox> outBoxListPending = outBoxRepository.buscarPendentes();
        for(OutBox outBox : outBoxListPending){
            outBox.setStatus(OutBoxStatus.PUBLISHED);
            outBox.setPublished_at(Instant.now());
            messageRabbitMQ.send(outBox.getDestino(), outBox.getRoutingKey(), outBox.getPayload(), outBox.getType());
        }
    }

    public OutBox verificarRejeitados(UUID sagaId){
        return outBoxRepository.compensarTransacao(sagaId);
    }




}

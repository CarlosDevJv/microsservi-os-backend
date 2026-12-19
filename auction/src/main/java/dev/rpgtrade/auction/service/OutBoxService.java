package dev.rpgtrade.auction.service;

import dev.rpgtrade.auction.converter.JsonConvertImpl;
import dev.rpgtrade.auction.converter.MessageRabbitMQ;
import dev.rpgtrade.auction.model.entities.OutBox;
import dev.rpgtrade.auction.model.enums.OutBoxStatus;
import dev.rpgtrade.auction.repositories.OutBoxRepository;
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
    public void store(UUID sagaId, String destino, String rountingKey, Object content, String type){
        var json = jsonConvert.toJson(content);
        var outBox = new OutBox(destino, rountingKey, json);
        outBox.setSagaId(sagaId);
        outBox.setType(type);
        outBoxRepository.save(outBox);
    }

    @Transactional
        public void store(String destino, String routingKey, OutBox outBox){
        var json = jsonConvert.toJson(outBox.getPayload());
        outBox.setPayload(json);
        outBoxRepository.save(outBox);
    }

    @Transactional
    public void verificarCoinsPendencia(){

        List<OutBox> outBoxListPending = outBoxRepository.buscarCoinsPendentes();
        for(OutBox outBox : outBoxListPending){
            outBox.setStatus(OutBoxStatus.PUBLISHED);
            outBox.setPublished_at(Instant.now());
            messageRabbitMQ.send(outBox.getDestino(), outBox.getRoutingKey(), outBox.getPayload(), outBox.getType());
        }
    }

    @Transactional
    public void verificarItemPendencia(){

        List<OutBox> outBoxListPending = outBoxRepository.buscarItemPendentes();
        for(OutBox outBox : outBoxListPending){
            outBox.setStatus(OutBoxStatus.PUBLISHED);
            outBox.setPublished_at(Instant.now());
            messageRabbitMQ.send(outBox.getDestino(), outBox.getRoutingKey(), outBox.getPayload(), outBox.getType());
        }
    }

    @Transactional
    public void compensar(UUID sagaId){
        OutBox outBox = outBoxRepository.buscarCompensarTransacao(sagaId);
        outBox.setStatus(OutBoxStatus.PUBLISHED);
        outBox.setPublished_at(Instant.now());
        messageRabbitMQ.send(outBox.getDestino(), outBox.getRoutingKey(), outBox.getPayload(), outBox.getType());
    }


}

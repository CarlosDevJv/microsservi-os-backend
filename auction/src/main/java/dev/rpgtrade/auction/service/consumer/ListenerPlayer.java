package dev.rpgtrade.auction.service.consumer;

import dev.rpgtrade.auction.model.dto.response.CoinsReservados;
import dev.rpgtrade.auction.model.dto.response.CoinsRejeitado;
import dev.rpgtrade.auction.model.dto.response.ItemRejeitado;
import dev.rpgtrade.auction.model.dto.response.ItemReservado;
import dev.rpgtrade.auction.repositories.TransacaoRepository;
import dev.rpgtrade.auction.service.OrquestradorService;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RabbitListener(queues = "transacao.queue")
public class ListenerPlayer {

    @Autowired
    TransacaoRepository transacaoRepository;
    @Autowired OrquestradorService orquestradorService;

    @Transactional
    @RabbitHandler // Recebe a informação no lugar do RabbitListener
    public void coinsReservados(CoinsReservados coinsReservados){
        orquestradorService.confirmarReservarCoins(coinsReservados.sagaId());
    }

    @Transactional
    @RabbitHandler // Recebe a informação no lugar do RabbitListener
    public void reservaCoinsRejeita(CoinsRejeitado rejeitado){
        orquestradorService.reservaCoinsRejeitada(rejeitado);
    }

    @Transactional
    @RabbitHandler // Recebe a informação no lugar do RabbitListener
    public void reservaItemRejeita(ItemRejeitado rejeitado){
        orquestradorService.reservaItemRejeitada(rejeitado);
    }

    @Transactional
    @RabbitHandler
    public void itemReservado(ItemReservado itemReservado){
        orquestradorService.confirmarReservarItem(itemReservado.sagaId());
    }
}

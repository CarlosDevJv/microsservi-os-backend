package dev.rpgtrade.player.service;

import dev.rpgtrade.player.converter.JsonConvertImpl;
import dev.rpgtrade.player.converter.MessageRabbitMQ;
import dev.rpgtrade.player.model.dto.request.CoinsReservados;
import dev.rpgtrade.player.model.dto.request.Rejeitado;
import dev.rpgtrade.player.model.dto.response.LiberarCoins;
import dev.rpgtrade.player.model.dto.response.ReservarCoins;
import dev.rpgtrade.player.model.entities.OutBox;
import dev.rpgtrade.player.model.entities.Player;
import dev.rpgtrade.player.repositories.PlayerRepository;
import dev.rpgtrade.player.state.SagaStatus;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RabbitListener(queues = "player.queue")
public class PlayerService {

    @Autowired PlayerRepository playerRepository;
    @Autowired OutBoxService outBoxService;

    @RabbitHandler
    public void reservarCoins(ReservarCoins reservarCoins){
        if (reservarCoins == null){return;}

        Player sendPlayer;

        if (playerRepository.existsById(reservarCoins.sendPlayer())){
            sendPlayer = playerRepository.findById(reservarCoins.sendPlayer()).orElseThrow();
        } else {
            Rejeitado rejeitado = new Rejeitado(reservarCoins.sagaId()," ID do Remetente está incorreto");
            outBoxService.store(reservarCoins.sagaId(),"player_exchange", "transacao.player.validation", rejeitado, reservarCoins.coins(), Rejeitado.class.getSimpleName());
            outBoxService.verificarPendencia();
            return;}

        if (reservarCoins.coins() > sendPlayer.getCoins()){
            Rejeitado rejeitado = new Rejeitado(reservarCoins.sagaId(),"Saldo insuficiente");
            outBoxService.store(reservarCoins.sagaId(),"player_exchange", "transacao.player.validation", rejeitado, reservarCoins.coins(), Rejeitado.class.getSimpleName());
            outBoxService.verificarPendencia();
            return;
        }


        CoinsReservados coinsReservados = new CoinsReservados(reservarCoins.sagaId());
        outBoxService.store(reservarCoins.sagaId(),"player_exchange", "transacao.player.validation", coinsReservados, reservarCoins.coins(), CoinsReservados.class.getSimpleName());
        sendPlayer.setCoins(sendPlayer.getCoins() - reservarCoins.coins());
        playerRepository.save(sendPlayer);
        outBoxService.verificarPendencia();
    }

    @RabbitHandler
    public void liberarCoins(LiberarCoins liberarCoins){
        OutBox outBox = outBoxService.verificarRejeitados(liberarCoins.sagaId());
            Player player = playerRepository.findById(liberarCoins.sendPlayer()).orElseThrow();
            player.setCoins(player.getCoins() + outBox.getCoins());

            playerRepository.save(player);
    }
}

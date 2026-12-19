package dev.rpgtrade.auction.service;

import dev.rpgtrade.auction.model.dto.TransacaoDto;
import dev.rpgtrade.auction.model.dto.request.LiberarCoins;
import dev.rpgtrade.auction.model.dto.request.ReservarCoins;
import dev.rpgtrade.auction.model.dto.request.ReservarItem;
import dev.rpgtrade.auction.model.entities.Transacao;
import dev.rpgtrade.auction.repositories.TransacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TransacaoService {
    @Autowired TransacaoRepository transacaoRepository;
    @Autowired OutBoxService outBoxService;

    @Transactional
    public Transacao iniciarTransacao(TransacaoDto transacaoDto){
        if (transacaoDto == null){return null;}

        Transacao transacao = new Transacao(transacaoDto);
        transacaoRepository.save(transacao);
        return transacao;
    }

    public void reservarCoins(UUID sagaId){
        Transacao transacao = transacaoRepository.findTransacaoBySagaId(sagaId);

        if (transacao == null){return;}

        outBoxService.store(transacao.getSagaId(), "transacao_exchange", "transacao.player.validation", transacao, ReservarCoins.class.getSimpleName());
        outBoxService.verificarCoinsPendencia(); // Tem q tá vendo se isso aqui tpa certo

    }

    public void reservarItem(UUID sagaId){
        Transacao transacao = transacaoRepository.findTransacaoBySagaId(sagaId);
        if (transacao == null){return;}

        ReservarItem reservarItem = new ReservarItem(sagaId, transacao.getItemId());

        outBoxService.store(transacao.getSagaId(), "transacao_exchange", "transacao.inventory.validation", reservarItem, ReservarItem.class.getSimpleName());
        outBoxService.verificarItemPendencia();
    }

    public void compensarTransacao(UUID sagaId){
        Transacao transacao = transacaoRepository.findTransacaoBySagaId(sagaId);
        if (transacao == null){return;}

        LiberarCoins liberarCoins = new LiberarCoins(sagaId, transacao.getSendPlayer());
        outBoxService.store(liberarCoins.sagaId(),"transacao_exchange", "transacao.player.validation", liberarCoins, LiberarCoins.class.getSimpleName());
        outBoxService.compensar(sagaId);
    }
}

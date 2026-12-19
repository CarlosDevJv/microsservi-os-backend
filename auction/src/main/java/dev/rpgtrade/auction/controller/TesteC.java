package dev.rpgtrade.auction.controller;

import dev.rpgtrade.auction.model.dto.TransacaoDto;
import dev.rpgtrade.auction.model.entities.Transacao;
import dev.rpgtrade.auction.service.OrquestradorService;
import dev.rpgtrade.auction.service.TransacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TesteC {
    
    @Autowired
    TransacaoService transacaoService;
    @Autowired
    OrquestradorService orquestradorService;

    @PostMapping("/teste")
    public void teste(@RequestBody TransacaoDto transacaoDto){
        Transacao transacao = transacaoService.iniciarTransacao(transacaoDto);

        if (transacao != null){
            orquestradorService.iniciar(transacao.getSagaId());
        }
    }
}

package dev.rpgtrade.auction.service;

import dev.rpgtrade.auction.model.dto.request.LiberarCoins;
import dev.rpgtrade.auction.model.dto.response.CoinsRejeitado;
import dev.rpgtrade.auction.model.dto.response.ItemRejeitado;
import dev.rpgtrade.auction.model.entities.Transacao;
import dev.rpgtrade.auction.model.events.SagaEvents;
import dev.rpgtrade.auction.model.state.SagaStatus;
import dev.rpgtrade.auction.model.enums.StepStatus;
import dev.rpgtrade.auction.repositories.OutBoxRepository;
import dev.rpgtrade.auction.repositories.TransacaoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.StateMachineEventResult;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.support.DefaultStateMachineContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
public class OrquestradorService {

    @Autowired StateMachineFactory<SagaStatus, SagaEvents> stateMachineFactory;
    @Autowired TransacaoRepository transacaoRepository;
    @Autowired OutBoxService outBoxService;
    @Autowired TransacaoService transacaoService;
    @Autowired OutBoxRepository outBoxRepository;





    private StateMachine<SagaStatus, SagaEvents> carregarMaquina(UUID sagaId, SagaStatus status, SagaEvents event){
         //Inicia e hidrata o estado
        var stateMachine = stateMachineFactory.getStateMachine(sagaId.toString());

        var context = new DefaultStateMachineContext<SagaStatus, SagaEvents>(status, null, null, null);
        stateMachine.stopReactively().block();

        stateMachine.getStateMachineAccessor().withRegion().resetStateMachineReactively(context).block();

        stateMachine.startReactively().block();

        try {
            var message = MessageBuilder
                    .withPayload(event)
                    .build();

            var maquinaResultado = stateMachine.sendEvent(Mono.just(message)).blockLast();

            if (maquinaResultado == null || maquinaResultado.getResultType() != StateMachineEventResult.ResultType.ACCEPTED){
                throw new RuntimeException("Evento Negado"); // Tratar o retorno 500 no Controller
            }
        }finally {
            stateMachine.stopReactively().block();
        }
        return stateMachine;
    }

    @Transactional
    public void iniciar(UUID sagaId){
        Transacao transacao = transacaoRepository.findById(sagaId).orElseThrow(() -> new EntityNotFoundException("Transação incorreta"));

        var stateMachine = carregarMaquina(sagaId, transacao.getStatus(), SagaEvents.RESERVE_COIN);

        transacao.setStatus(stateMachine.getState().getId());
        transacaoRepository.save(transacao);
        transacaoService.reservarCoins(sagaId);

    }

    public void compensarTransacao(UUID sagaId){
        Transacao transacao = transacaoRepository.findTransacaoBySagaId(sagaId);

        var stateMachine = carregarMaquina(sagaId, transacao.getStatus(), SagaEvents.COMPENSATE);
        transacao.setStatus(stateMachine.getState().getId());
        transacaoRepository.save(transacao);
        transacaoService.compensarTransacao(sagaId);

        finalizarTransacao(sagaId);


    }

    public void confirmarReservarCoins(UUID sagaId){
        Transacao transacao;
        try {
            transacao = transacaoRepository.findTransacaoBySagaId(sagaId);
        } catch (RuntimeException e){
            throw new RuntimeException("TRANSAÇAO NÃO EXISTE");
        }

        var stateMachine = carregarMaquina(sagaId, transacao.getStatus(), SagaEvents.CONFIRM_COIN);

        transacao.setCoinsStep(StepStatus.RESERVED);
        transacao.setStatus(stateMachine.getState().getId());
        transacaoRepository.save(transacao);
        System.out.println("Moedas reservadas");
        reservarItem(sagaId);

    }

    public void reservarItem(UUID sagaId){
        Transacao transacao;
        try {
            transacao = transacaoRepository.findTransacaoBySagaId(sagaId);
        } catch (RuntimeException e){
            throw new RuntimeException("TRANSAÇAO NÃO EXISTE");
        }

        var stateMachine = carregarMaquina(sagaId, transacao.getStatus(), SagaEvents.RESERVE_ITEM);
        transacao.setStatus(stateMachine.getState().getId());
        transacaoService.reservarItem(sagaId);

    }

    // Crie o método do orquestrador que faça a conexão da peste toda!
    public void confirmarReservarItem(UUID sagaId){
        Transacao transacao;
        try {
            transacao = transacaoRepository.findTransacaoBySagaId(sagaId);
        } catch (RuntimeException e) {
            throw new RuntimeException("TRANSAÇAO NÃO EXISTE");
        }

        var stateMachine = carregarMaquina(sagaId, transacao.getStatus(), SagaEvents.CONFIRM_ITEM);
        transacao.setItemStep(StepStatus.RESERVED);
        transacao.setStatus(stateMachine.getState().getId());
        transacaoRepository.save(transacao);
        System.out.println("Item reservado");

        finalizarTransacao(sagaId);
    }

    public void reservaItemRejeitada(ItemRejeitado rejeitado){
        Transacao transacao;
        try {
            transacao = transacaoRepository.findTransacaoBySagaId(rejeitado.sagaId());
        } catch (RuntimeException e){
            throw new RuntimeException("TRANSAÇAO NÃO EXISTE");
        }
        var stateMachine = carregarMaquina(rejeitado.sagaId(), transacao.getStatus(), SagaEvents.ITEM_REJECTED);
        transacao.setItemStep(StepStatus.REJECTED);
        transacao.setMotivoFalha(rejeitado.motivo());
        transacao.setStatus(stateMachine.getState().getId());
        transacaoRepository.save(transacao);

        compensarTransacao(rejeitado.sagaId());
    }

    public void reservaCoinsRejeitada(CoinsRejeitado rejeitado){
        Transacao transacao;
        try {
            transacao = transacaoRepository.findTransacaoBySagaId(rejeitado.sagaId());
        } catch (RuntimeException e){
            throw new RuntimeException("TRANSAÇAO NÃO EXISTE");
        }
        var stateMachine = carregarMaquina(rejeitado.sagaId(), transacao.getStatus(), SagaEvents.COINS_REJECTED);

        transacao.setCoinsStep(StepStatus.REJECTED);
        transacao.setMotivoFalha(rejeitado.motivo());
        transacao.setStatus(stateMachine.getState().getId());
        transacaoRepository.save(transacao);

        finalizarTransacao(rejeitado.sagaId());
    }

    public void finalizarTransacao(UUID sagaId){
        Transacao transacao = transacaoRepository.findTransacaoBySagaId(sagaId);


        var stateMachine = carregarMaquina(sagaId, transacao.getStatus(), SagaEvents.END);
        transacao.setStatus(stateMachine.getState().getId());
        transacaoRepository.save(transacao);
    }


}

package dev.rpgtrade.auction.config;

import dev.rpgtrade.auction.model.events.SagaEvents;
import dev.rpgtrade.auction.model.state.SagaStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.listener.StateMachineListener;
import org.springframework.statemachine.state.State;
import org.springframework.statemachine.transition.Transition;

import java.util.EnumSet;

@Configuration
@EnableStateMachineFactory
public class StateMachineConfig extends StateMachineConfigurerAdapter<SagaStatus, SagaEvents> {

    @Override
    public void configure(StateMachineStateConfigurer<SagaStatus, SagaEvents> stateConfigurer) throws Exception {
        stateConfigurer
                .withStates()
                .initial(SagaStatus.PENDING)
                .states(EnumSet.allOf(SagaStatus.class))
                .end(SagaStatus.END);
    }

    @Override
    public void configure(StateMachineConfigurationConfigurer<SagaStatus, SagaEvents> configurer) throws Exception{
        configurer
                .withConfiguration()
                .autoStartup(true)
                .listener(listener());
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<SagaStatus, SagaEvents> transitionConfigurer) throws Exception{
        transitionConfigurer
                .withExternal() // Inicia e reserva moeda
                    .source(SagaStatus.PENDING)
                    .target(SagaStatus.WAITING_COINS)
                    .event(SagaEvents.RESERVE_COIN)
                .and()

                .withExternal() // Confirma moeda
                    .source(SagaStatus.WAITING_COINS)
                    .target(SagaStatus.CONFIRMED_COINS)
                    .event(SagaEvents.CONFIRM_COIN)
                .and()

                .withExternal() // Em caso de falha na reserva de coins
                .source(SagaStatus.WAITING_COINS)
                .target(SagaStatus.END)
                .event(SagaEvents.COINS_REJECTED)
                .and()

                .withExternal() // Reserva item
                    .source(SagaStatus.CONFIRMED_COINS)
                    .target(SagaStatus.WAITING_ITEM)
                    .event(SagaEvents.RESERVE_ITEM)
                .and()

                .withExternal() // Confirmar item
                    .source(SagaStatus.WAITING_ITEM)
                    .target(SagaStatus.CONFIRMED_ITEM)
                    .event(SagaEvents.CONFIRM_ITEM)
                .and()

                .withExternal() // Em caso de falha na reserva do item
                .source(SagaStatus.WAITING_ITEM)
                .target(SagaStatus.REJECTED)
                .event(SagaEvents.ITEM_REJECTED)
                .and()

                .withExternal() // Compensar transação
                    .source(SagaStatus.REJECTED)
                    .target(SagaStatus.COMPENSATING)
                    .event(SagaEvents.COMPENSATE)
                .and()

                .withExternal() // Encerrar transação compensada
                    .source(SagaStatus.COMPENSATING)
                    .target(SagaStatus.END)
                    .event(SagaEvents.END)
                .and()

                .withExternal() // Finalizar
                .source(SagaStatus.CONFIRMED_ITEM)
                .target(SagaStatus.END)
                .event(SagaEvents.END)
                .and();
    }


    @Bean
    public StateMachineListener<SagaStatus, SagaEvents> listener(){ return new StateMachineListener<SagaStatus, SagaEvents>() {
        @Override
        public void stateChanged(State<SagaStatus, SagaEvents> state, State<SagaStatus, SagaEvents> state1) {}

        @Override
        public void stateEntered(State<SagaStatus, SagaEvents> state) {}

        @Override
        public void stateExited(State<SagaStatus, SagaEvents> state) {}

        @Override
        public void eventNotAccepted(Message<SagaEvents> message) {}

        @Override
        public void transition(Transition<SagaStatus, SagaEvents> transition) {}

        @Override
        public void transitionStarted(Transition<SagaStatus, SagaEvents> transition) {}

        @Override
        public void transitionEnded(Transition<SagaStatus, SagaEvents> transition) {}

        @Override
        public void stateMachineStarted(StateMachine<SagaStatus, SagaEvents> stateMachine) {}

        @Override
        public void stateMachineStopped(StateMachine<SagaStatus, SagaEvents> stateMachine) {}

        @Override
        public void stateMachineError(StateMachine<SagaStatus, SagaEvents> stateMachine, Exception e) {}

        @Override
        public void extendedStateChanged(Object o, Object o1) {}

        @Override
        public void stateContext(StateContext<SagaStatus, SagaEvents> stateContext) {}
    };
    }


}

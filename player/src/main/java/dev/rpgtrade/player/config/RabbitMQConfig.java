package dev.rpgtrade.player.config;

import dev.rpgtrade.player.model.dto.request.CoinsReservados;
import dev.rpgtrade.player.model.dto.request.Rejeitado;
import dev.rpgtrade.player.model.dto.response.ConfirmarCoins;
import dev.rpgtrade.player.model.dto.response.LiberarCoins;
import dev.rpgtrade.player.model.dto.response.ReservarCoins;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {


    @Bean
    public DirectExchange transacaoExchange(){
        return new DirectExchange("transacao_exchange");
    }

    @Bean
    public DirectExchange playerExchange(){
        return new DirectExchange("player_exchange");
    }


    @Bean
    Binding binding(Queue queue, DirectExchange transacaoExchange){
        return BindingBuilder.bind(queue).to(transacaoExchange).with("transacao.player.validation");
    }

    @Bean
    public Queue queue(){ return new Queue("player.queue");}

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory){
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public ApplicationListener<ApplicationReadyEvent> applicationReadyEventApplicationListener(RabbitAdmin rabbitAdmin){
        return event ->rabbitAdmin.initialize();
    }

    @Bean
    public JacksonJsonMessageConverter jacksonJsonMessageConverter(){
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();

        DefaultClassMapper classMapper = new DefaultClassMapper();
        Map<String, Class<?>> classMap = new HashMap<>();
        classMap.put("CoinsReservados", CoinsReservados.class);
        classMap.put("Rejeitado", Rejeitado.class);
        classMap.put("ConfirmarCoins", ConfirmarCoins.class);
        classMap.put("ReservarCoins", ReservarCoins.class);
        classMap.put("LiberarCoins", LiberarCoins.class);
        classMapper.setIdClassMapping(classMap);
        classMapper.setTrustedPackages("Rejeitado");
        classMapper.setTrustedPackages("ReservarCoins");
        classMapper.setTrustedPackages("CoinsReservados");
        classMapper.setTrustedPackages("LiberarCoins");

        converter.setClassMapper(classMapper);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, JacksonJsonMessageConverter converter){
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(converter);
        return rabbitTemplate;
    }
//    @Bean
//    public DefaultClassMapper classMapper(){ // método para que as classes sejam lidas automaticamente - TESTE
//        DefaultClassMapper classMapper = new DefaultClassMapper();
//        Map<String, Class<?>> classMap = new HashMap<>();
//        classMap.put("CoinsReservados", CoinsReservados.class);
//        classMap.put("Rejeitado", Rejeitado.class);
//        classMap.put("ConfirmarCoins", ConfirmarCoins.class);
//        classMap.put("ReservarCoins", ReservarCoins.class);
//        classMapper.setIdClassMapping(classMap);
//        return classMapper;
//    }
}

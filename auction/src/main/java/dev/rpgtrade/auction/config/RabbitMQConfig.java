package dev.rpgtrade.auction.config;

import dev.rpgtrade.auction.model.dto.request.ConfirmarCoins;
import dev.rpgtrade.auction.model.dto.request.ReservarCoins;
import dev.rpgtrade.auction.model.dto.response.CoinsReservados;
import dev.rpgtrade.auction.model.dto.response.CoinsRejeitado;
import dev.rpgtrade.auction.model.dto.response.ItemRejeitado;
import dev.rpgtrade.auction.model.dto.response.ItemReservado;
import org.springframework.amqp.core.*;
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
    public DirectExchange auctionExchange(){
        return new DirectExchange("transacao_exchange");
    }



    @Bean
    public Queue queue(){ return new Queue("transacao.queue");}

    @Bean
    Binding bindingPlayer(Queue queue, DirectExchange playerExchange){
        return BindingBuilder.bind(queue).to(playerExchange).with("transacao.player.validation");
    }
    @Bean
    Binding bindingInventory(Queue queue, DirectExchange inventoryExchange){
        return BindingBuilder.bind(queue).to(inventoryExchange).with("transacao.inventory.validation");
    }

    @Bean
    public DirectExchange playerExchange(){
        return new DirectExchange("player_exchange");
    }

    @Bean
    public DirectExchange inventoryExchange(){
        return new DirectExchange("inventory_exchange");
    }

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
        classMap.put("Rejeitado", CoinsRejeitado.class);
        classMap.put("ConfirmarCoins", ConfirmarCoins.class);
        classMap.put("ReservarCoins", ReservarCoins.class);
        classMap.put("ItemReservado", ItemReservado.class);
        classMap.put("ItemRejeitado", ItemRejeitado.class);
        classMapper.setIdClassMapping(classMap);
        classMapper.setTrustedPackages("Rejeitado");
        classMapper.setTrustedPackages("CoinsReservados");
        classMapper.setTrustedPackages("ItemRejeitado");
        classMapper.setTrustedPackages("ReservarCoins");
        classMapper.setTrustedPackages("ItemReservado");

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
//        classMapper.setTrustedPackages("Rejeitado");
//        return classMapper;
//    }
}

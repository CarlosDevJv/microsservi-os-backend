package dev.rpgtrade.inventory.config;

import dev.rpgtrade.inventory.model.dto.*;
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
        return new DirectExchange("inventory_exchange");
    }


    @Bean
    Binding binding(Queue queue, DirectExchange transacaoExchange){
        return BindingBuilder.bind(queue).to(transacaoExchange).with("transacao.inventory.validation");
    }

    @Bean
    public Queue queue(){ return new Queue("inventory.queue");}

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
        classMap.put("ItemReservado", ItemReservado.class);
        classMap.put("ItemRejeitado", ItemRejeitado.class);
        classMap.put("ConfirmarItem", ConfirmarItem.class);
        classMap.put("ReservarItem", ReservarItem.class);
        classMap.put("LiberarItem", LiberarItem.class);
        classMapper.setIdClassMapping(classMap);
        classMapper.setTrustedPackages("ItemRejeitado");
        classMapper.setTrustedPackages("ReservarItem");
        classMapper.setTrustedPackages("ItemReservado");
        classMapper.setTrustedPackages("LiberarItem");
        classMapper.setTrustedPackages("ConfirmarItem");
        converter.setClassMapper(classMapper);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, JacksonJsonMessageConverter converter){
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(converter);
        return rabbitTemplate;
    }
}

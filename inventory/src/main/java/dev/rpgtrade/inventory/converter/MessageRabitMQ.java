package dev.rpgtrade.inventory.converter;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.nio.charset.StandardCharsets;

@Component
public class MessageRabitMQ implements MessageSender{

    private static final String TYPE_ID_HEADER = "__TypeId__";

    private final RabbitTemplate rabbitTemplate;

    public MessageRabitMQ (RabbitTemplate rabbitTemplate){
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void send(String destino, String routingKey, String content, String type) {
        Assert.hasText(type, "O tipo da mensagem é obrigatório");

        Message message = MessageBuilder.withBody(content.getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setContentEncoding(StandardCharsets.UTF_8.name())
                .setType(type)
                .setHeader(TYPE_ID_HEADER, type)
                .build();

        rabbitTemplate.send(destino, routingKey, message);
        }
}

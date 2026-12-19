package dev.rpgtrade.player.converter;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.nio.charset.StandardCharsets;

@Component
public class MessageRabbitMQ implements MessageSender{
        private static final String TYPE_ID_HEADER = "__TypeId__";

    private final RabbitTemplate rabbitTemplate;

    public MessageRabbitMQ(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void send(String exchange, String routingKey, String content, String typeId) {
        Assert.hasText(typeId, "O tipo da mensagem é obrigatório");

        Message message = MessageBuilder.withBody(content.getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setContentEncoding(StandardCharsets.UTF_8.name())
                .setType(typeId)
                .setHeader(TYPE_ID_HEADER, typeId) // Diz o tipo da mensagem para que seja mais fácil verificar qual vai ser o dto usado
                .build();

        rabbitTemplate.send(exchange, routingKey, message);
    }

}

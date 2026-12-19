package dev.rpgtrade.inventory.converter;

public interface MessageSender {

    void send(String destino, String routingKey, String content, String type);
}

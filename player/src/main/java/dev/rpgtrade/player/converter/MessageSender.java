package dev.rpgtrade.player.converter;

public interface MessageSender {

    void send(String destino, String routingKey, String content, String type);
}

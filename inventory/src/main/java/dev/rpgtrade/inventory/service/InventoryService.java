package dev.rpgtrade.inventory.service;

import dev.rpgtrade.inventory.model.dto.ItemRejeitado;
import dev.rpgtrade.inventory.model.dto.ItemReservado;
import dev.rpgtrade.inventory.model.dto.ReservarItem;
import dev.rpgtrade.inventory.repositories.ItemRepository;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
@RabbitListener(queues = "inventory.queue")
public class InventoryService {

    @Autowired
    OutBoxService outBoxSerivce;
    @Autowired ItemRepository itemRepository;

    @RabbitHandler
    public void resevarItem(ReservarItem reservarItem){
        if(!itemRepository.existsById(reservarItem.itemId())){
            ItemRejeitado itemRejeitado = new ItemRejeitado(reservarItem.sagaId(), "Item não existe");
            outBoxSerivce.store(reservarItem.sagaId(), "inventory_exchange", "transacao.inventory.validation", itemRejeitado, ItemRejeitado.class.getSimpleName() );
        }else {

        ItemReservado itemReservado = new ItemReservado(reservarItem.sagaId());
        outBoxSerivce.store(reservarItem.sagaId(), "inventory_exchange", "transacao.inventory.validation", itemReservado, ItemReservado.class.getSimpleName());
        }
    }
}

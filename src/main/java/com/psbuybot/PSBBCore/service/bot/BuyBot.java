package com.psbuybot.PSBBCore.service.bot;

import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class BuyBot implements AbstractBot {

    @Autowired
    OrderService orderService;

    @Override
    public String go(String messageText, long telegramId, Update update) {
        List<Order> orders = orderService.getAllOrdersByTelegramId(telegramId);
        Order order = orders.get(0);
        LocalDateTime date = order.getDate();
        return "Твой заказ:\n" +
                "Наименование товара: " + order.getItemName() + "\n" +
                "Цена товара: " + order.getPrice() + "₽\n" +
                "Дата заказа: " + date.getHour() + ":" + date.getMinute() + " " + date.getDayOfMonth() + "/" + date.getMonthValue() + "\n" +
                "Ваш комментарий: " + "Соси хуй" + "\n\n" +
                "Для оплаты товара переведите " + order.getPrice() + "₽" + " в ВТБ по номеру +79013545741";
    }
}

package com.psbuybot.PSBBCore.service;

import com.psbuybot.PSBBCore.model.Order;

import java.util.List;

public interface OrderService {
    void saveOrder(Order order);
    Order getOrderByTelegramId(Long telegramId);
    List<Order> getAllOrderByTelegramId(Long telegramId);
}

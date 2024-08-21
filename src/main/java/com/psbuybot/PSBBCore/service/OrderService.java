package com.psbuybot.PSBBCore.service;

import com.psbuybot.PSBBCore.model.Order;

public interface OrderService {
    void saveOrder(Order order);
    Order getOrderByTelegramId(Long telegramId);
}

package com.psbuybot.PSBBCore.service;

import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.model.enums.OrderState;

import java.util.List;

public interface OrderService {
    void saveOrder(Order order);
    List<Order> getAllOrderByTelegramId(Long telegramId);
    List<Order> getAllOrders();
    List<Order> getAllActualOrders();
    List<Order> getAllOrdersByState(OrderState state);
}

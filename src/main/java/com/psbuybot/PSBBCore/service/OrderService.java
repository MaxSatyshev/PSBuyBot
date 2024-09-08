package com.psbuybot.PSBBCore.service;

import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.model.enums.OrderState;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderService {
    void saveOrder(Order order);
    void deleteOrder(Order order);
    List<Order> getAllOrdersByTelegramId(Long telegramId);
    List<Order> getAllOrdersByDate(LocalDateTime date);
    List<Order> getAllOrders();
    List<Order> getAllActualOrders();
    List<Order> getAllOrdersByState(OrderState state);
}

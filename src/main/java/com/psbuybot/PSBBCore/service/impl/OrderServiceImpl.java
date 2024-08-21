package com.psbuybot.PSBBCore.service.impl;

import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.repository.OrderRepository;
import com.psbuybot.PSBBCore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    @Autowired
    OrderRepository orderRepository;

    @Override
    public void saveOrder(Order order) {
        orderRepository.save(order);
    }

    @Override
    public Order getOrderByTelegramId(Long telegramId) {
        return orderRepository.findOrderByTelegramUserId(telegramId);
    }

    @Override
    public List<Order> getAllOrderByTelegramId(Long telegramId) {
        return orderRepository.findAllOrderByTelegramUserId(telegramId);
    }
}

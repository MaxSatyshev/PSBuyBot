package com.psbuybot.PSBBCore.service.impl;

import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.model.enums.OrderState;
import com.psbuybot.PSBBCore.repository.OrderRepository;
import com.psbuybot.PSBBCore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
    public void deleteOrder(Order order) {
        orderRepository.delete(order);
    }

    @Override
    public List<Order> getAllOrdersByTelegramId(Long telegramId) {
        return orderRepository.findAllOrdersByTelegramUserId(telegramId);
    }

    @Override
    public List<Order> getAllOrdersByDate(LocalDateTime date) {
        return orderRepository.findAllOrdersByDate(date);
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public List<Order> getAllActualOrders() {
        return orderRepository.findAllActualOrders();
    }

    @Override
    public List<Order> getAllOrdersByState(OrderState state) {
        return new ArrayList<>(getAllActualOrders().stream()
                .filter(order -> order.getState() == state)
                .toList());
    }
}

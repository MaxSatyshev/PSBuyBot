package com.psbuybot.PSBBCore.repository;

import com.psbuybot.PSBBCore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>  {

    Order findOrderById(Long id);
    Order findOrderByTelegramUserId(Long id);
}

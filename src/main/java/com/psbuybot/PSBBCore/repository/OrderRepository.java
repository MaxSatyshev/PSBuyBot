package com.psbuybot.PSBBCore.repository;

import com.psbuybot.PSBBCore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>  {
    List<Order> findAllOrdersByTelegramUserId(Long telegramId);
    @Query(nativeQuery = true, value = "SELECT * FROM \"order\" WHERE state IN ('CREATE', 'IN_PROGRESS', 'IN_DELIVERY', 'IN_MODERATION')")
    List<Order> findAllActualOrders();
    @Query(nativeQuery = true, value = "SELECT * FROM \"order\" WHERE date >= :dateParam AND date < (CAST(:dateParam AS timestamp) + INTERVAL '1 DAY')")
    List<Order> findAllOrdersByDate(@Param("dateParam") LocalDateTime dateParam);
}

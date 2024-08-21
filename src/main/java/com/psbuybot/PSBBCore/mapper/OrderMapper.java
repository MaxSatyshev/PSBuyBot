package com.psbuybot.PSBBCore.mapper;

import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.model.dto.OrderDto;
import lombok.experimental.UtilityClass;

@UtilityClass
public class OrderMapper {

    public static Order map(OrderDto orderDto) {
        return Order.builder()
                .telegramUserId(orderDto.getTelegramUserId())
                .type(orderDto.getType())
                .itemDescription(orderDto.getItemDescription())
                .state(orderDto.getState())
                .price(orderDto.getPrice())
                .date(orderDto.getDate())
                .comment(orderDto.getComment())
                .build();
    }
}

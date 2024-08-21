package com.psbuybot.PSBBCore.model.dto;

import com.psbuybot.PSBBCore.model.enums.OrderState;
import com.psbuybot.PSBBCore.model.enums.ItemType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@EqualsAndHashCode
@SuperBuilder
@Data
@RequiredArgsConstructor
public class OrderDto {
    private Long telegramUserId;
    private ItemType type;
    private String itemDescription;
    private OrderState state;
    private Integer price;
    private LocalDateTime date;
    private String comment;
}

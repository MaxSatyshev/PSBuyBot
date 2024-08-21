package com.psbuybot.PSBBCore.model;

import com.psbuybot.PSBBCore.model.enums.OrderState;
import com.psbuybot.PSBBCore.model.enums.ItemType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "telegram_user_id")
    private Long telegramUserId;

    @Column(name = "type")
    @Enumerated(value = EnumType.STRING)
    private ItemType type;

    @Column(name = "item_description")
    private String itemDescription;

    @Column(name = "state")
    @Enumerated(value = EnumType.STRING)
    private OrderState state;

    @Column(name = "price")
    private Integer price;

    @Column(name = "date")
    private LocalDateTime date;

    @Column(name = "comment")
    private String comment;
}

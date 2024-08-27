package com.psbuybot.PSBBCore.model.dto;

import com.psbuybot.PSBBCore.model.enums.Category;
import com.psbuybot.PSBBCore.model.enums.ItemType;
import com.psbuybot.PSBBCore.model.enums.SubCategory;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.stereotype.Component;

@Component
@EqualsAndHashCode
@SuperBuilder
@Data
@RequiredArgsConstructor
public class ItemDto {
    private Long id;
    private ItemType type;
    private Category category;
    private SubCategory subCategory;
    private String name;
    private Integer count;
    private Integer price;
}

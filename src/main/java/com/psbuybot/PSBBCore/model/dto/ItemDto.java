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
    private ItemType type;
    private Category category;
    private SubCategory subCategory;
    private String description;
    private Integer count;
}

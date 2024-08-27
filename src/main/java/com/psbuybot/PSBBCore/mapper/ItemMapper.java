package com.psbuybot.PSBBCore.mapper;

import com.psbuybot.PSBBCore.model.Item;
import com.psbuybot.PSBBCore.model.dto.ItemDto;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ItemMapper {

    public static Item map(ItemDto itemDto) {
        return Item.builder()
                .id(itemDto.getId())
                .type(itemDto.getType())
                .name(itemDto.getName())
                .category(itemDto.getCategory())
                .subCategory(itemDto.getSubCategory())
                .price(itemDto.getPrice())
                .count(itemDto.getCount())
                .build();
    }

    public static ItemDto mapToDto(Item item) {
        return ItemDto.builder()
                .id(item.getId())
                .type(item.getType())
                .name(item.getName())
                .category(item.getCategory())
                .subCategory(item.getSubCategory())
                .price(item.getPrice())
                .count(item.getCount())
                .build();
    }
}

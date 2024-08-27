package com.psbuybot.PSBBCore.service;

import com.psbuybot.PSBBCore.model.Item;
import com.psbuybot.PSBBCore.model.enums.Category;

import java.util.List;

public interface ItemService {
    void saveItem(Item item);
    void deleteItem(Item item);
    Item getItemByName(String name);
    List<Item> getAllItems();
    List<Item> getAllItemsByCategory(Category category);
    String buildSonyMessage(StringBuilder sb);
    String buildXboxMessage(StringBuilder sb);
    String buildNintendoMessage(StringBuilder sb);
    String buildServiceMessage(StringBuilder sb);
}

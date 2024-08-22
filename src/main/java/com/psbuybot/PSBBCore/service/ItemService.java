package com.psbuybot.PSBBCore.service;

import com.psbuybot.PSBBCore.model.Item;
import com.psbuybot.PSBBCore.model.enums.Category;

import java.util.List;

public interface ItemService {
    void saveItem(Item item);
    Item getItemByName(String name);
    List<Item> getAllItems();
    List<Item> getAllItemsByCategory(Category category);
}

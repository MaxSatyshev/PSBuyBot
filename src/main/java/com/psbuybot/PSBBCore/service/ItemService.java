package com.psbuybot.PSBBCore.service;

import com.psbuybot.PSBBCore.model.Item;
import com.psbuybot.PSBBCore.model.enums.Category;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.util.List;

public interface ItemService {
    void saveItem(Item item);
    void deleteItem(Item item);
    Item getItemByName(String name);
    List<Item> getAllItems();
    List<Item> getAllItemsByCategory(Category category);
    String buildSonyMessage(StringBuilder stringBuilder);
    String buildXboxMessage(StringBuilder stringBuilder);
    String buildNintendoMessage(StringBuilder stringBuilder);
    String buildServiceMessage(StringBuilder stringBuilder);
    void buildSonyMessageWithButton(InlineKeyboardMarkup inlineKeyboardMarkup);
    void buildXboxMessageWithButton(InlineKeyboardMarkup inlineKeyboardMarkup);
    void buildNintendoMessageWithButton(InlineKeyboardMarkup inlineKeyboardMarkup);
    void buildServiceMessageWithButton(InlineKeyboardMarkup inlineKeyboardMarkup);
    void buildItemsButton(List<Item> items, InlineKeyboardMarkup inlineKeyboardMarkup, boolean needBackButton);
}

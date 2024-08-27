package com.psbuybot.PSBBCore.service.impl;

import com.psbuybot.PSBBCore.model.Item;
import com.psbuybot.PSBBCore.model.enums.Category;
import com.psbuybot.PSBBCore.model.enums.SubCategory;
import com.psbuybot.PSBBCore.repository.ItemRepository;
import com.psbuybot.PSBBCore.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.psbuybot.PSBBCore.model.enums.Category.*;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    @Autowired
    private ItemRepository itemRepository;

    @Override
    public void saveItem(Item item) {
        itemRepository.save(item);
    }

    @Override
    public void deleteItem(Item item) {
        itemRepository.delete(item);
    }

    @Override
    public Item getItemByName(String name) {
        return itemRepository.findByName(name);
    }

    @Override
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    @Override
    public List<Item> getAllItemsByCategory(Category category) {
        return new ArrayList<>(getAllItems().stream()
                .filter(item -> item.getCategory() == category)
                .toList());
    }

    public String buildSonyMessage(StringBuilder sb) {
        List<Item> items = getAllItemsByCategory(Sony);

        sb.append("----------Sony----------");
        buildItemsMessageWithSubCategory(sb, items);

        return sb.toString();
    }

    public String buildXboxMessage(StringBuilder sb) {
        List<Item> items = getAllItemsByCategory(Xbox);

        sb.append("----------Xbox----------");
        buildItemsMessageWithSubCategory(sb, items);

        return sb.toString();
    }

    public String buildNintendoMessage(StringBuilder sb) {
        List<Item> items = getAllItemsByCategory(Nintendo);

        sb.append("----------Nintendo----------");
        buildItemsMessageWithSubCategory(sb, items);

        return sb.toString();
    }

    public String buildServiceMessage(StringBuilder sb) {
        List<Item> subscribeItems = getAllItemsByCategory(Subscribe);
        List<Item> gamesItems = getAllItemsByCategory(Games);

        sb.append("----------Service----------");
        buildItemsMessage(sb, subscribeItems);
        buildItemsMessage(sb, gamesItems);

        return sb.toString();
    }

    private void buildItemsMessageWithSubCategory(StringBuilder sb, List<Item> items) {
        SubCategory currentSubCategory = null;
        items.sort(Comparator.comparing(Item::getSubCategory));
        for (Item item : items) {
            // Проверяем смену категории
            if (!item.getSubCategory().equals(currentSubCategory)) {
                currentSubCategory = item.getSubCategory();
                sb.append("\n");
            }

            // Добавляем информацию об элементе
            appendItemInfo(sb, item);
        }
        sb.append("\n");
    }

    private void buildItemsMessage(StringBuilder sb, List<Item> items) {
        for (Item item : items) {
            appendItemInfo(sb, item);
        }
        sb.append("\n");
    }

    private void appendItemInfo(StringBuilder sb, Item item) {
        sb.append(item.getName())
                .append(": ")
                .append(item.getCount())
                .append(" шт. ")
                .append(item.getPrice())
                .append(" ₽\n");
    }
}

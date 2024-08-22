package com.psbuybot.PSBBCore.service.impl;

import com.psbuybot.PSBBCore.model.Item;
import com.psbuybot.PSBBCore.model.enums.Category;
import com.psbuybot.PSBBCore.repository.ItemRepository;
import com.psbuybot.PSBBCore.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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
}

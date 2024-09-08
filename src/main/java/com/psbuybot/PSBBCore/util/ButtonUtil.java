package com.psbuybot.PSBBCore.util;

import lombok.experimental.UtilityClass;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class ButtonUtil {
    public void setBackButton(InlineKeyboardMarkup inlineKeyboardMarkup, String call) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        ButtonUtil.setButton(rowsInLine, "Назад", call);
        inlineKeyboardMarkup.setKeyboard(rowsInLine);
    }

    public void setButton(InlineKeyboardMarkup inlineKeyboardMarkup, String text, String call) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        ButtonUtil.setButton(rowsInLine, text, call);
        inlineKeyboardMarkup.setKeyboard(rowsInLine);
    }

    public void setButton(List<List<InlineKeyboardButton>> rowsInLine, String text, String call) {
        List<InlineKeyboardButton> rowInLine = new ArrayList<>();

        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        button.setCallbackData(call);

        rowInLine.add(button);
        rowsInLine.add(rowInLine);
    }

    public void setButton(List<List<InlineKeyboardButton>> rowsInLine, String text) {
        List<InlineKeyboardButton> rowInLine = new ArrayList<>();

        InlineKeyboardButton itemButton = new InlineKeyboardButton();
        itemButton.setText(text);
        itemButton.setCallbackData(text);

        rowInLine.add(itemButton);
        rowsInLine.add(rowInLine);
    }

    public void setButtonWithCall(List<List<InlineKeyboardButton>> rowsInLine, String callText) {
        List<InlineKeyboardButton> rowInLine = new ArrayList<>();

        InlineKeyboardButton itemButton = new InlineKeyboardButton();
        itemButton.setText(callText);
        itemButton.setCallbackData("/" + callText.toLowerCase());

        rowInLine.add(itemButton);
        rowsInLine.add(rowInLine);
    }

    public void setMenuButtons(InlineKeyboardMarkup inlineKeyboardMarkup) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        List<InlineKeyboardButton> rowInLine1 = new ArrayList<>();
        List<InlineKeyboardButton> rowInLine2 = new ArrayList<>();

        InlineKeyboardButton profileButton = new InlineKeyboardButton();
        profileButton.setText("Мой профиль");
        profileButton.setCallbackData("/profile");

        InlineKeyboardButton balanceButton = new InlineKeyboardButton();
        balanceButton.setText("Пополнить баланс");
        balanceButton.setCallbackData("/balance");

        InlineKeyboardButton historyButton = new InlineKeyboardButton();
        historyButton.setText("История заказов");
        historyButton.setCallbackData("/history");

        InlineKeyboardButton productsButton = new InlineKeyboardButton();
        productsButton.setText("Товары");
        productsButton.setCallbackData("/products");

        InlineKeyboardButton serviceButton = new InlineKeyboardButton();
        serviceButton.setText("Услуги");
        serviceButton.setCallbackData("/service");

        rowInLine1.addAll(
                List.of(
                        profileButton, balanceButton
                )
        );
        rowInLine2.addAll(
                List.of(
                        historyButton, productsButton, serviceButton
                )
        );

        rowsInLine.addAll(
                List.of(
                        rowInLine1, rowInLine2
                )
        );

        inlineKeyboardMarkup.setKeyboard(rowsInLine);
    }
}

package com.psbuybot.PSBBCore.service.bot;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

public interface AbstractBot {
    String go(String messageText, long telegramId, Update update, InlineKeyboardMarkup inlineKeyboardMarkup);
}

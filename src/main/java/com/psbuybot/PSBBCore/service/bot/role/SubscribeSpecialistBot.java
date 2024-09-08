package com.psbuybot.PSBBCore.service.bot.role;

import com.psbuybot.PSBBCore.service.AppUserService;
import com.psbuybot.PSBBCore.service.bot.AbstractBot;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

@Component
@RequiredArgsConstructor
public class SubscribeSpecialistBot implements AbstractBot {

    @Autowired
    private AppUserService appUserService;

    @Override
    public String go(String messageText, long telegramId, Update update, InlineKeyboardMarkup inlineKeyboardMarkup) {
        return null;
    }
}

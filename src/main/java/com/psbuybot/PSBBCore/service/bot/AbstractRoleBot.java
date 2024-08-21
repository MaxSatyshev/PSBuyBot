package com.psbuybot.PSBBCore.service.bot;

import org.telegram.telegrambots.meta.api.objects.Update;

public interface AbstractRoleBot {
    String go(String messageText, long telegramId, Update update);
}

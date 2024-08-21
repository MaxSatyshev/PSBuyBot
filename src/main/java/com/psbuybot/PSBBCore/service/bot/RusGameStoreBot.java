package com.psbuybot.PSBBCore.service.bot;

import com.psbuybot.PSBBCore.model.AppUser;
import com.psbuybot.PSBBCore.service.AppUserService;
import com.psbuybot.PSBBCore.service.bot.role.ClientBot;
import com.psbuybot.PSBBCore.service.bot.role.ManagerBot;
import com.psbuybot.PSBBCore.service.bot.role.SubscribeSpecialistBot;
import com.psbuybot.PSBBCore.service.bot.role.TechSpecialistBot;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import static com.psbuybot.PSBBCore.model.enums.UserRole.CLIENT;

@Component
@RequiredArgsConstructor
@Getter
public class RusGameStoreBot extends TelegramLongPollingBot {

    @Value("${bot.name}")
    private String botUsername;
    @Value("${bot.token}")
    private String botToken;

    @Autowired
    private AppUserService appUserService;
    @Autowired
    private ClientBot clientBot;
    @Autowired
    private ManagerBot managerBot;
    @Autowired
    private TechSpecialistBot techSpecialistBot;
    @Autowired
    private SubscribeSpecialistBot subscribeSpecialistBot;

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long telegramId = update.getMessage().getChatId();

            AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);

            if (appUser == null || appUser.getRole() == CLIENT) {
                sendMessage(
                        telegramId,
                        clientBot.go(messageText, telegramId, update)
                );
            } else {
                switch (appUser.getRole()) {
                    case MANAGER -> sendMessage(telegramId, managerBot
                            .go(messageText, telegramId, update));
                    case TECH_SPECIALIST -> sendMessage(telegramId, techSpecialistBot
                            .go(messageText, telegramId, update));
                    case SUBSCRIBE_SPECIALIST -> sendMessage(telegramId, subscribeSpecialistBot
                            .go(messageText, telegramId, update));
                }
            }
        }
    }

    private void sendMessage(long telegramId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(telegramId));
        message.setText(text);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}

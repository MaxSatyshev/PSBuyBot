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
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import static com.psbuybot.PSBBCore.model.enums.AppUserState.MAKING_ORDER;
import static com.psbuybot.PSBBCore.model.enums.UserRole.CLIENT;
import static com.psbuybot.PSBBCore.service.impl.AppUserServiceImpl.isNotFinishedRegistration;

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
    private BuyBot buyBot;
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
        if (update.hasCallbackQuery()) {
            Message message = update.getCallbackQuery().getMessage();
            message.setText(update.getCallbackQuery().getData());
            update.setMessage(message);
        }

        if ((update.hasMessage() && update.getMessage().hasText())) {
            String messageText = update.getMessage().getText();
            long telegramId = update.getMessage().getChatId();
            // Создаем клавиатуру
            InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();

            AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);
            boolean isNoReg = isNotFinishedRegistration(appUser);

            if (isNoReg) {
                sendMessage(
                        telegramId,
                        clientBot.go(messageText, telegramId, update, inlineKeyboardMarkup),
                        null
                );
            } else if(appUser.getRole() == CLIENT && appUser.getState() == MAKING_ORDER) {
                String msg = buyBot.go(messageText, telegramId, update, inlineKeyboardMarkup);
                checkKeyboardAndSendMessage(msg, telegramId, inlineKeyboardMarkup);
            } else {
                switch (appUser.getRole()) {
                    case CLIENT -> {
                        String msg = clientBot.go(messageText, telegramId, update, inlineKeyboardMarkup);
                        checkKeyboardAndSendMessage(msg, telegramId, inlineKeyboardMarkup);
                    }
                    case MANAGER -> {
                        String msg = managerBot.go(messageText, telegramId, update, inlineKeyboardMarkup);
                        checkKeyboardAndSendMessage(msg, telegramId, inlineKeyboardMarkup);
                    }
                    case TECH_SPECIALIST -> {
                        String msg = techSpecialistBot.go(messageText, telegramId, update, inlineKeyboardMarkup);
                        checkKeyboardAndSendMessage(msg, telegramId, inlineKeyboardMarkup);
                    }
                    case SUBSCRIBE_SPECIALIST -> {
                        String msg = subscribeSpecialistBot.go(messageText, telegramId, update, inlineKeyboardMarkup);
                        checkKeyboardAndSendMessage(msg, telegramId, inlineKeyboardMarkup);
                    }
                }
            }
        }
    }

    private void checkKeyboardAndSendMessage(String msg, Long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        if (inlineKeyboardMarkup.getKeyboard() == null) {
            sendMessage(telegramId, msg, null);
        } else {
            sendMessage(telegramId, msg, inlineKeyboardMarkup);
        }
    }

    private void sendMessage(long telegramId, String text, InlineKeyboardMarkup inlineKeyboardMarkup) {
        SendMessage message = new SendMessage();
        message.enableMarkdown(true);
        message.setChatId(String.valueOf(telegramId));
        message.setText(text);
        message.setReplyMarkup(inlineKeyboardMarkup);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}

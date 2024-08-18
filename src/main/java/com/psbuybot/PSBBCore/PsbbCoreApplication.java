package com.psbuybot.PSBBCore;

import com.psbuybot.PSBBCore.model.RusGameStoreBot;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@SpringBootApplication
public class PsbbCoreApplication {

    public static void main(String[] args) throws TelegramApiException {
		ConfigurableApplicationContext context = SpringApplication.run(PsbbCoreApplication.class, args);
		try {
			TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
			botsApi.registerBot(context.getBean(RusGameStoreBot.class));
		} catch (TelegramApiException e) {
			e.printStackTrace();
		}
    }
}

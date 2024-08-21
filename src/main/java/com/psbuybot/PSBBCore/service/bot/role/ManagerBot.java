package com.psbuybot.PSBBCore.service.bot.role;

import com.psbuybot.PSBBCore.model.AppUser;
import com.psbuybot.PSBBCore.service.AppUserService;
import com.psbuybot.PSBBCore.service.OrderService;
import com.psbuybot.PSBBCore.service.bot.AbstractRoleBot;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
@RequiredArgsConstructor
public class ManagerBot implements AbstractRoleBot {

    @Autowired
    private AppUserService appUserService;
    @Autowired
    private OrderService orderService;

    @Override
    public String go(String messageText, long telegramId, Update update) {
        return switch (messageText) {
            case "/start" -> startCommandReceived(telegramId);
//            case "/orders" -> showOrders(telegramId);
//            case "/item" -> showItem(telegramId);
//            case "/create" -> createItem(telegramId);
//            case "/update" -> updateItem(telegramId); нахуй не надо
//            case "/delete" -> deleteItem(telegramId);
//            case "/history" -> ordersHistory(telegramId);
            default -> "Для использования бота введите команду /start";
        };
    }

    private String startCommandReceived(long telegramId) {
        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);
        return appUser.getFullName() + " - Менеджер.\n\n" +
                "Количество непринятых заказов: " + 3 + "\n" +
                "Заказов завершено: " + 0 + "\n" +
                "Курьеров на заказе: " + 2 + "\n\n" +
                LocalDateTime.now(ZoneId.of("UTC+3")) + "\n\n" +
                "Меню:" + "\n" +
                "/item - Ассортимент" + "\n" +
                "/history - История заказов" + "\n" +
                "/orders - Актуальные заказы";
    }
}

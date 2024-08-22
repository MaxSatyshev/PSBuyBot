package com.psbuybot.PSBBCore.service.bot.role;

import com.psbuybot.PSBBCore.model.AppUser;
import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.model.enums.OrderState;
import com.psbuybot.PSBBCore.service.AppUserService;
import com.psbuybot.PSBBCore.service.OrderService;
import com.psbuybot.PSBBCore.service.bot.AbstractBot;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static com.psbuybot.PSBBCore.model.enums.OrderState.*;

@Component
@RequiredArgsConstructor
public class ManagerBot implements AbstractBot {

    @Autowired
    private AppUserService appUserService;
    @Autowired
    private OrderService orderService;

    @Override
    public String go(String messageText, long telegramId, Update update) {
        return switch (messageText) {
            case "/start" -> startCommandReceived(telegramId);
            case "/orders" -> showOrders();
            case "/orders_created" -> showCreatedOrders();
            case "/orders_in_progress" -> showInProgressOrders();
            case "/orders_in_delivery" -> showInDeliveryOrders();
            case "/item" -> showItem(telegramId);
            case "/create" -> createItem(telegramId);
            case "/delete" -> deleteItem(telegramId);
            case "/history" -> ordersHistory(telegramId);
            default -> "Для использования бота введите команду /start";
        };
    }

    private String showOrders() {
        return """
                Выберите нужный пункт меню:
                1. Ожидают модерации /orders_created
                2. Ожидают доставки /orders_in_progress
                3. Доставляются /orders_in_delivery""";
    }

    private String showCreatedOrders() {
        StringBuilder sb = new StringBuilder();
        List<Order> orders = orderService.getAllOrdersByState(CREATE);

        buildOrdersMessage(sb, orders);
        return sb.toString();
    }

    private String showInProgressOrders() {
        StringBuilder sb = new StringBuilder();
        List<Order> orders = orderService.getAllOrdersByState(IN_PROGRESS);

        buildOrdersMessage(sb, orders);
        return sb.toString();
    }

    private String showInDeliveryOrders() {
        StringBuilder sb = new StringBuilder();
        List<Order> orders = orderService.getAllOrdersByState(IN_DELIVERY);

        buildOrdersMessage(sb, orders);
        return sb.toString();
    }

    private void buildOrdersMessage(StringBuilder sb, List<Order> orders) {
        for(Order order : orders) {
            LocalDateTime date = order.getDate();
            //AppUser appUser = appUserService.getAppUserByTelegramId(order.getTelegramUserId());

            String comment = order.getComment();
            if (comment.isBlank()) comment = "комментарий не добавлен.";
            String orderMsg = "Заказ №" + order.getId() +":\n" +
                    "Имя заказчика: " + "Мураитов Алексей" + "\n" +
                    "Наименование товара: " + order.getItemName() + "\n" +
                    "Цена товара: " + order.getPrice() + "₽\n" +
                    "Дата заказа: " + date.getHour() + ":" + date.getMinute() + " " + date.getDayOfMonth() + "/" + date.getMonthValue() + "\n" +
                    "Комментарий к заказу: " + comment + "\n" +
                    "------------------------------\n";
            sb.append(orderMsg);
        }
    }

    private String showItem(long telegramId) {
        return null;
    }

    private String createItem(long telegramId) {
        return null;
    }

    private String deleteItem(long telegramId) {
        return null;
    }

    private String ordersHistory(long telegramId) {
        return null;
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

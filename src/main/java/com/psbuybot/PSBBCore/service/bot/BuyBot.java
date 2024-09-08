package com.psbuybot.PSBBCore.service.bot;

import com.psbuybot.PSBBCore.model.AppUser;
import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.model.enums.OrderState;
import com.psbuybot.PSBBCore.service.AppUserService;
import com.psbuybot.PSBBCore.service.OrderService;
import com.psbuybot.PSBBCore.util.ButtonUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.time.LocalDateTime;
import java.util.*;

import static com.psbuybot.PSBBCore.model.enums.AppUserState.DEFAULT;
import static com.psbuybot.PSBBCore.model.enums.OrderState.*;
import static com.psbuybot.PSBBCore.util.DateTimeUtil.FORMATTER_DATE_TIME;

@Component
@RequiredArgsConstructor
public class BuyBot implements AbstractBot {

    @Autowired
    OrderService orderService;
    @Autowired
    AppUserService appUserService;

    @Override
    public String go(String messageText, long telegramId, Update update, InlineKeyboardMarkup inlineKeyboardMarkup) {
        return switch (messageText) {
                case "/pay" -> pay(telegramId, inlineKeyboardMarkup);
                case "/set_comment" -> setComment(telegramId);
                case "/moderation" -> moderation(telegramId, inlineKeyboardMarkup);
                case "/cancel" -> cancel(telegramId, inlineKeyboardMarkup);
                default -> showOrder(messageText, telegramId, inlineKeyboardMarkup);
            };
    }

    private String moderation(long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        ButtonUtil.setButton(inlineKeyboardMarkup, "Вернуться в меню", "/menu");

        AppUser user = appUserService.getAppUserByTelegramId(telegramId);
        user.setState(DEFAULT);
        appUserService.saveAppUser(user);

        Order order = getOrder(telegramId);
        order.setState(IN_MODERATION);
        orderService.saveOrder(order);

        return "Отлично! Ожидайте проверки оплаты, после её подтверждения с вами свяжется менеджер магазина";
    }

    private String showOrder(String messageText, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        ButtonUtil.setButton(rowsInLine, "Изменить комментарий", "/set_comment");
        ButtonUtil.setButton(rowsInLine, "Оплатить заказ", "/pay");
        ButtonUtil.setButton(rowsInLine, "Отмена", "/cancel");
        inlineKeyboardMarkup.setKeyboard(rowsInLine);

        Order order = getOrder(telegramId);
        if (order.getState() == MAKING_COMMENT) {
            order.setComment(messageText);
            order.setState(CREATE);
            orderService.saveOrder(order);
        }

        LocalDateTime date = order.getDate();
        String comment = order.getComment();
        comment = comment == null
                ? "Пусто"
                : comment;
        return "Твой заказ:\n" +
                "Номер заказа: " + "№" + order.getId() + "\n" +
                "Наименование товара: " + order.getItemName() + "\n" +
                "Цена товара: " + order.getPrice() + "₽\n" +
                "Дата заказа: " + date.format(FORMATTER_DATE_TIME) + "\n" +
                "Комментарий к заказу: " + comment;
    }

    private String setComment(long telegramId) {
        Order order = getOrder(telegramId);
        order.setState(MAKING_COMMENT);
        orderService.saveOrder(order);

        return "Введите комментарий к заказу:";
    }

    private String pay(long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        ButtonUtil.setButton(rowsInLine, "Я оплатил", "/moderation");
        ButtonUtil.setButton(rowsInLine, "Отмена", "/cancel");
        inlineKeyboardMarkup.setKeyboard(rowsInLine);

        Order order = getOrder(telegramId);
        return "Для оплаты товара переведите " + order.getPrice() + "₽" + " в ВТБ по номеру +79013545741\n" +
                "Внимание! При переводе оставьте комментарий с номером заказа (" + order.getId() + ")";
    }

    private String cancel(long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        ButtonUtil.setButton(inlineKeyboardMarkup, "Вернуться в меню", "/menu");

        AppUser user = appUserService.getAppUserByTelegramId(telegramId);
        user.setState(DEFAULT);
        appUserService.saveAppUser(user);
        List<Order> orders = orderService.getAllOrdersByTelegramId(telegramId);
        Optional<Order> order = orders.stream().max(Comparator.comparing(Order::getDate));
        order.ifPresent(value -> orderService.deleteOrder(value));
        return "Заказ успешно отменен";
    }

    private Order getOrder(long telegramId) {
        return orderService.getAllOrdersByTelegramId(telegramId).stream()
                .filter(orderFilter ->
                        orderFilter.getState() == OrderState.CREATE || orderFilter.getState() == MAKING_COMMENT
                )
                .findFirst()
                .get();
    }
}

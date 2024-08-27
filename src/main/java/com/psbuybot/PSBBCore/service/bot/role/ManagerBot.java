package com.psbuybot.PSBBCore.service.bot.role;

import com.psbuybot.PSBBCore.model.AppUser;
import com.psbuybot.PSBBCore.model.Item;
import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.model.dto.ItemDto;
import com.psbuybot.PSBBCore.model.enums.AppUserState;
import com.psbuybot.PSBBCore.service.AppUserService;
import com.psbuybot.PSBBCore.service.ItemService;
import com.psbuybot.PSBBCore.service.OrderService;
import com.psbuybot.PSBBCore.service.bot.AbstractBot;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static com.psbuybot.PSBBCore.mapper.ItemMapper.map;
import static com.psbuybot.PSBBCore.mapper.ItemMapper.mapToDto;
import static com.psbuybot.PSBBCore.model.enums.AppUserState.*;
import static com.psbuybot.PSBBCore.model.enums.OrderState.*;

@Component
@RequiredArgsConstructor
public class ManagerBot implements AbstractBot {

    @Autowired
    private AppUserService appUserService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private ItemService itemService;

    ItemDto CRUDItem;

    @Override
    public String go(String messageText, long telegramId, Update update) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);
        AppUserState state = user.getState();

        if (state != DEFAULT && !messageText.equals("/cancel")) {
            return switch (state) {
                case DELETE_ITEM -> deleteItem(messageText, telegramId);
                case UPDATE_ITEM -> updateCountItem(messageText, telegramId);
                case CREATE_ITEM -> createItem(messageText, telegramId);
                default -> "Произошло чёт не то, поздравляю ты нашел баг. Держи шоколадку :)";
            };
        }

        return switch (messageText) {
            case "/start" -> startCommandReceived(telegramId);
            case "/orders" -> showOrders();
            case "/orders_created" -> showCreatedOrders();
            case "/orders_in_progress" -> showInProgressOrders();
            case "/orders_in_delivery" -> showInDeliveryOrders();
            case "/item" -> showItem();
            case "/create" -> createItem(messageText, telegramId);
            case "/delete" -> deleteItem(messageText, telegramId);
            case "/update" -> updateCountItem(messageText, telegramId);
            case "/cancel" -> cancel(telegramId);
            case "/history" -> ordersHistory();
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
        for (Order order : orders) {
            LocalDateTime date = order.getDate();
            AppUser appUser = appUserService.getAppUserByTelegramId(order.getTelegramUserId());

            String comment = order.getComment();
            if (comment.isBlank()) comment = "комментарий не добавлен.";
            String orderMsg = "Заказ №" + order.getId() + ":\n" +
                    "Имя заказчика: " + appUser.getFullName() + "\n" +
                    "Наименование товара: " + order.getItemName() + "\n" +
                    "Цена товара: " + order.getPrice() + "₽\n" +
                    "Дата заказа: " + date.getHour() + ":" + date.getMinute() + " " + date.getDayOfMonth() + "/" + date.getMonthValue() + "\n" +
                    "Комментарий к заказу: " + comment + "\n" +
                    "------------------------------\n";
            sb.append(orderMsg);
        }
    }

    private String showItem() {
        StringBuilder sb = new StringBuilder();

        sb.append("Текущий ассортимент:\n\n");
        itemService.buildSonyMessage(sb);
        itemService.buildXboxMessage(sb);
        itemService.buildNintendoMessage(sb);
        itemService.buildServiceMessage(sb);

        sb.append(
                """
                        ------------------------------
                        Добавить товар /create
                        Удалить товар /delete
                        Обновить количество товара /update"""
        );

        return sb.toString();
    }

    private String createItem(String messageText, long telegramId) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);
        Item item = itemService.getItemByName(messageText);
        String answer = "";
//        if (user.getState() == DEFAULT) {
//            user.setState(CREATE_ITEM);
//            appUserService.saveAppUser(user);
//            answer = "Введите наименование добавляемого товара\n" +
//                    "Для отмены - /cancel";
//        } else if (item == null) {
//            item = Item.builder()
//                    .name(messageText)
//                    .build();
//            itemService.saveItem(item);
//            answer = "Введите количество товара";
//        } else {
//            if (item.) {
//                item = Item.builder()
//                        .name(messageText)
//                        .build();
//                itemService.saveItem(item);
//                answer = "Введите количество товара";
//            } else if (item.getCount() == null) {
//                try {
//                    int count = Integer.parseInt(messageText);
//                    item.setCount(count);
//                    itemService.saveItem(item);
//                } catch (final NumberFormatException e) {
//                    return "Количество товара должно быть целым числом.";
//                }
//            }
//            if (item.ge)
//        }
        return answer;
    }

    private String deleteItem(String messageText, long telegramId) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);
        String answer;
        if (user.getState() == DEFAULT) {
            user.setState(DELETE_ITEM);
            appUserService.saveAppUser(user);
            answer = "Введите название удаляемого товара\n" +
                    "Для отмены - /cancel";
        } else {
            Item item = itemService.getItemByName(messageText);

            if (item == null) {
                answer = "Товар с таким именем не найден. Попробуй ещё раз\n" +
                        "Для отмены - /cancel";
            } else {
                itemService.deleteItem(item);
                answer = "Товар " + messageText + " успешно удален.";
                cancel(telegramId);
            }
        }
        return answer;
    }

    private String updateCountItem(String messageText, long telegramId) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);
        String answer;
        if (user.getState() == DEFAULT) {
            user.setState(UPDATE_ITEM);
            appUserService.saveAppUser(user);
            answer = "Введите название обновляемого товара\n" +
                    "Для отмены - /cancel";
        } else {
            if (CRUDItem == null) {
                Item item = itemService.getItemByName(messageText);
                if (item == null) {
                    answer = "Товар с таким именем не найден. Попробуйте ещё раз\n" +
                            "Для отмены - /cancel";
                } else {
                    CRUDItem = mapToDto(item);
                    answer = "Введите количество товара";
                }
            } else {
                try {
                    int count = Integer.parseInt(messageText);
                    CRUDItem.setCount(count);
                    itemService.saveItem(map(CRUDItem));
                    answer = "Количество товара " + messageText + " успешно обновлено.";
                    cancel(telegramId);
                } catch (NumberFormatException e) {
                    return "Количество товара введено некорректно, пожалуйста введите целое число";
                }
            }
        }
        return answer;
    }

    private String cancel(long telegramId) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);
        user.setState(DEFAULT);
        appUserService.saveAppUser(user);

        CRUDItem = null;

        return showItem();
    }

    private String ordersHistory() {
        return null;
    }
}

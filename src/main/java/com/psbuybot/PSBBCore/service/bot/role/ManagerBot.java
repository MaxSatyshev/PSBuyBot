package com.psbuybot.PSBBCore.service.bot.role;

import com.psbuybot.PSBBCore.model.AppUser;
import com.psbuybot.PSBBCore.model.Item;
import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.model.dto.ItemDto;
import com.psbuybot.PSBBCore.model.enums.AppUserState;
import com.psbuybot.PSBBCore.model.enums.Category;
import com.psbuybot.PSBBCore.model.enums.SubCategory;
import com.psbuybot.PSBBCore.service.AppUserService;
import com.psbuybot.PSBBCore.service.ItemService;
import com.psbuybot.PSBBCore.service.OrderService;
import com.psbuybot.PSBBCore.service.bot.AbstractBot;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

import static com.psbuybot.PSBBCore.mapper.ItemMapper.map;
import static com.psbuybot.PSBBCore.mapper.ItemMapper.mapToDto;
import static com.psbuybot.PSBBCore.model.enums.AppUserState.*;
import static com.psbuybot.PSBBCore.model.enums.Category.*;
import static com.psbuybot.PSBBCore.model.enums.ItemType.PRODUCT;
import static com.psbuybot.PSBBCore.model.enums.ItemType.SERVICE;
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
                case CHECK_HISTORY -> ordersHistory(messageText, telegramId);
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
            case "/history" -> ordersHistory(messageText, telegramId);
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

    //--------------------------------------------Создание товара-------------------------------------------------------

    private String createItem(String messageText, long telegramId) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);

        // Состояние пользователя
        if (user.getState() == DEFAULT) {
            beginItemCreation(user);
            return "Введите название добавляемого товара\nДля отмены - /cancel";
        }

        if (CRUDItem == null) {
            return handleNewItemCreation(messageText);
        }

        return handleExistingItemCreation(messageText, telegramId);
    }

    private void beginItemCreation(AppUser user) {
        user.setState(CREATE_ITEM);
        appUserService.saveAppUser(user);
    }

    private String handleNewItemCreation(String messageText) {
        Item item = itemService.getItemByName(messageText);
        if (item != null) {
            return "Товар с таким именем уже существует\nДля отмены добавления - /cancel";
        }

        CRUDItem = ItemDto.builder().name(messageText).build();
        return "Введите количество товара";
    }

    private String handleExistingItemCreation(String messageText, long telegramId) {
        String answer = "";

        if (CRUDItem.getCount() == null) {
            answer = parseAndSetCount(messageText);
        } else if (CRUDItem.getPrice() == null) {
            answer = parseAndSetPrice(messageText);
        } else if (CRUDItem.getCategory() == null) {
            answer = parseAndSetCategory(messageText, telegramId);
        } else if (CRUDItem.getSubCategory() == null) {
            answer = parseAndSetSubCategory(messageText, telegramId);
        }

        return answer;
    }

    private String parseAndSetCount(String messageText) {
        return parseInteger(messageText, (count) -> {
            CRUDItem.setCount(count);
            return "Введите цену товара";
        }, "Количество товара должно быть целым числом.");
    }

    private String parseAndSetPrice(String messageText) {
        return parseInteger(messageText, (price) -> {
            CRUDItem.setPrice(price);
            return getCategoryPrompt();
        }, "Цена товара должна быть целым числом.");
    }

    private String getCategoryPrompt() {
        return """
                Введите категорию товара из представленных ниже:
                SONY
                XBOX
                NINTENDO
                SUBSCRIBE
                GAMES""";
    }

    private String parseAndSetCategory(String messageText, long telegramId) {
        try {
            Category category = Category.valueOf(messageText.toUpperCase());
            CRUDItem.setCategory(category);
            return handleCategorySelection(category, telegramId);
        } catch (IllegalArgumentException e) {
            return "Категория введена некорректно.";
        }
    }

    private String handleCategorySelection(Category category, long telegramId) {
        if (category == SONY || category == XBOX || category == NINTENDO) {
            return """
                    Введите подкатегорию товара из представленных ниже:
                    GAME_STATION
                    CONTROLLER
                    CHARGING_STATION""";
        } else {
            CRUDItem.setType(SERVICE);
            itemService.saveItem(map(CRUDItem));
            String answer = String.format("Товар %s успешно добавлен!", CRUDItem.getName());
            cancel(telegramId);
            return answer;
        }
    }

    private String parseAndSetSubCategory(String messageText, long telegramId) {
        try {
            SubCategory subCategory = SubCategory.valueOf(messageText.toUpperCase());
            CRUDItem.setSubCategory(subCategory);
            CRUDItem.setType(PRODUCT);
            itemService.saveItem(map(CRUDItem));
            String answer = String.format("Товар %s успешно добавлен!", CRUDItem.getName());
            cancel(telegramId);
            return answer;
        } catch (IllegalArgumentException e) {
            return "Подкатегория введена некорректно.";
        }
    }

    //--------------------------------------------Удаление товара-------------------------------------------------------

    private String deleteItem(String messageText, long telegramId) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);

        if (user.getState() == DEFAULT) {
            initiateItemDeletion(user);
            return "Введите название удаляемого товара\nДля отмены - /cancel";
        }

        return processItemDeletion(messageText, telegramId);
    }

    private void initiateItemDeletion(AppUser user) {
        user.setState(DELETE_ITEM);
        appUserService.saveAppUser(user);
    }

    private String processItemDeletion(String messageText, long telegramId) {
        Item item = itemService.getItemByName(messageText);

        if (item == null) {
            return "Товар с таким именем не найден. Попробуй ещё раз\nДля отмены - /cancel";
        }

        itemService.deleteItem(item);
        cancel(telegramId);
        return "Товар " + messageText + " успешно удален.";
    }

    //--------------------------------------------Обновление количества товара------------------------------------------

    private String updateCountItem(String messageText, long telegramId) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);

        if (user.getState() == DEFAULT) {
            initiateItemUpdate(user);
            return "Введите название обновляемого товара\nДля отмены - /cancel";
        }

        return processItemCountUpdate(messageText, telegramId);
    }

    private void initiateItemUpdate(AppUser user) {
        user.setState(UPDATE_ITEM);
        appUserService.saveAppUser(user);
    }

    private String processItemCountUpdate(String messageText, long telegramId) {
        if (CRUDItem == null) {
            return handleItemSearch(messageText);
        } else {
            return handleCountUpdate(messageText, telegramId);
        }
    }

    private String handleItemSearch(String messageText) {
        Item item = itemService.getItemByName(messageText);

        if (item == null) {
            return "Товар с таким именем не найден. Попробуйте ещё раз\nДля отмены - /cancel";
        }

        CRUDItem = mapToDto(item);
        return "Введите количество товара";
    }

    private String handleCountUpdate(String messageText, long telegramId) {
        return parseInteger(messageText, (count) -> {
            CRUDItem.setPrice(count);
            CRUDItem.setCount(count);
            itemService.saveItem(map(CRUDItem));
            String answer = String.format("Количество товара %s успешно обновлено!", CRUDItem.getName());
            cancel(telegramId);
            return answer;
        }, "Количество товара должно быть целым числом.");
    }

    //------------------------------------------------------------------------------------------------------------------

    private String ordersHistory(String messageText, long telegramId) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);

        if (user.getState() == DEFAULT) {
            user.setState(CHECK_HISTORY);
            appUserService.saveAppUser(user);
            return "Укажите дату заказа в таком формате: 2003-07-09";
        } else {
            try {
                LocalDate date = LocalDate.parse(messageText);
                List<Order> orders = orderService.getAllOrdersByDate(date.atStartOfDay());

                StringBuilder sb = new StringBuilder();
                buildOrdersMessage(sb, orders);

                if (sb.isEmpty()) {
                    return "Заказы за указанную дату не найдены.";
                } else {
                    cancel(telegramId);
                    return sb.toString();
                }
            } catch (DateTimeParseException ex) {
                return "Дата введена некорректно, попробуйте ещё раз или отмените поиск: /cancel";
            }
        }
    }

    //--------------------------------------------Util CRUD-------------------------------------------------------------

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

    private String parseInteger(String messageText, Function<Integer, String> setField, String errorMessage) {
        try {
            int value = Integer.parseInt(messageText);
            return setField.apply(value);
        } catch (NumberFormatException e) {
            return errorMessage;
        }
    }

    private String cancel(long telegramId) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);
        AppUserState state = user.getState();

        List<AppUserState> CRUDStates = List.of(CREATE_ITEM, DELETE_ITEM, UPDATE_ITEM);

        if (CRUDStates.contains(state)) {
            user.setState(DEFAULT);
            appUserService.saveAppUser(user);
            CRUDItem = null;
            return showItem();
        } else if (state == CHECK_HISTORY) {
            user.setState(DEFAULT);
            appUserService.saveAppUser(user);
            return startCommandReceived(telegramId);
        }
        return startCommandReceived(telegramId);
    }
}

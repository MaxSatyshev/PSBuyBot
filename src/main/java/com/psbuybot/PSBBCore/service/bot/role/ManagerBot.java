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
import com.psbuybot.PSBBCore.util.ButtonUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static com.psbuybot.PSBBCore.mapper.ItemMapper.map;
import static com.psbuybot.PSBBCore.mapper.ItemMapper.mapToDto;
import static com.psbuybot.PSBBCore.model.enums.AppUserState.*;
import static com.psbuybot.PSBBCore.model.enums.Category.*;
import static com.psbuybot.PSBBCore.model.enums.ItemType.PRODUCT;
import static com.psbuybot.PSBBCore.model.enums.ItemType.SERVICE;
import static com.psbuybot.PSBBCore.model.enums.OrderState.*;
import static com.psbuybot.PSBBCore.util.DateTimeUtil.FORMATTER_DATE_TIME;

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
    public String go(String messageText, long telegramId, Update update, InlineKeyboardMarkup inlineKeyboardMarkup) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);
        AppUserState state = user.getState();

        if (state != DEFAULT && !messageText.equals("/cancel")) {
            return switch (state) {
                case DELETE_ITEM -> deleteItem(messageText, telegramId, inlineKeyboardMarkup);
                case UPDATE_ITEM -> updateCountItem(messageText, telegramId, inlineKeyboardMarkup);
                case CREATE_ITEM -> createItem(messageText, telegramId, inlineKeyboardMarkup);
                case CHECK_HISTORY -> ordersHistory(messageText, telegramId, inlineKeyboardMarkup);
                default -> "Произошло чёт не то, поздравляю ты нашел баг. Держи шоколадку :)";
            };
        }

        return switch (messageText) {
            case "/start" -> startCommandReceived(telegramId, inlineKeyboardMarkup);
            case "/orders" -> showOrders(inlineKeyboardMarkup);
            case "/orders_created" -> showCreatedOrders(inlineKeyboardMarkup);
            case "/orders_in_progress" -> showInProgressOrders(inlineKeyboardMarkup);
            case "/orders_in_delivery" -> showInDeliveryOrders(inlineKeyboardMarkup);
            case "/item" -> showItem(inlineKeyboardMarkup);
            case "/create" -> createItem(messageText, telegramId, inlineKeyboardMarkup);
            case "/delete" -> deleteItem(messageText, telegramId, inlineKeyboardMarkup);
            case "/update" -> updateCountItem(messageText, telegramId, inlineKeyboardMarkup);
            case "/cancel" -> cancel(telegramId, inlineKeyboardMarkup);
            case "/history" -> ordersHistory(messageText, telegramId, inlineKeyboardMarkup);
            default -> "Для использования бота введите команду /start";
        };
    }

    private String startCommandReceived(long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        ButtonUtil.setButton(rowsInLine, "Ассортимент", "/item");
        ButtonUtil.setButton(rowsInLine, "История заказов", "/history");
        ButtonUtil.setButton(rowsInLine, "Актуальные заказы", "/orders");
        inlineKeyboardMarkup.setKeyboard(rowsInLine);

        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);
        return appUser.getFullName() + " - Менеджер.\n\n" +
                "Количество непринятых заказов: " + 3 + "\n" +
                "Заказов завершено: " + 0 + "\n" +
                "Курьеров на заказе: " + 2 + "\n\n" +
                "Меню:";
    }

    private String showOrders(InlineKeyboardMarkup inlineKeyboardMarkup) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        ButtonUtil.setButton(rowsInLine, "Ожидают модерации", "/orders_created");
        ButtonUtil.setButton(rowsInLine, "Ожидают доставки", "/orders_in_progress");
        ButtonUtil.setButton(rowsInLine, "Доставляются", "/orders_in_delivery");
        ButtonUtil.setButton(rowsInLine, "Назад", "/start");
        inlineKeyboardMarkup.setKeyboard(rowsInLine);
        return "Выберите нужный пункт меню:";
    }

    private String showCreatedOrders(InlineKeyboardMarkup inlineKeyboardMarkup) {
        StringBuilder sb = new StringBuilder();
        List<Order> orders = orderService.getAllOrdersByState(IN_MODERATION);

        ButtonUtil.setBackButton(inlineKeyboardMarkup, "/orders");

        buildOrdersMessage(sb, orders);
        return sb.isEmpty()
                ? "Заказы не найдены."
                : sb.toString();
    }

    private String showInProgressOrders(InlineKeyboardMarkup inlineKeyboardMarkup) {
        StringBuilder sb = new StringBuilder();
        List<Order> orders = orderService.getAllOrdersByState(WAIT_DELIVERY);

        ButtonUtil.setBackButton(inlineKeyboardMarkup, "/orders");

        buildOrdersMessage(sb, orders);
        return sb.isEmpty()
                ? "Заказы не найдены."
                : sb.toString();
    }

    private String showInDeliveryOrders(InlineKeyboardMarkup inlineKeyboardMarkup) {
        StringBuilder sb = new StringBuilder();
        List<Order> orders = orderService.getAllOrdersByState(IN_DELIVERY);

        ButtonUtil.setBackButton(inlineKeyboardMarkup, "/orders");

        buildOrdersMessage(sb, orders);
        return sb.isEmpty()
                ? "Заказы не найдены."
                : sb.toString();
    }

    private String showItem(InlineKeyboardMarkup inlineKeyboardMarkup) {
        StringBuilder sb = new StringBuilder();

        sb.append("Текущий ассортимент:\n\n");
        itemService.buildSonyMessage(sb);
        itemService.buildXboxMessage(sb);
        itemService.buildNintendoMessage(sb);
        itemService.buildServiceMessage(sb);

        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        ButtonUtil.setButton(rowsInLine, "Добавить товар", "/create");
        ButtonUtil.setButton(rowsInLine, "Удалить товар", "/delete");
        ButtonUtil.setButton(rowsInLine, "Обновить количество товара", "/update");
        ButtonUtil.setButton(rowsInLine, "Назад", "/start");
        inlineKeyboardMarkup.setKeyboard(rowsInLine);

        return sb.toString();
    }

    //--------------------------------------------Создание товара-------------------------------------------------------

    private String createItem(String messageText, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);

        // Состояние пользователя
        if (user.getState() == DEFAULT) {
            beginItemCreation(user);
            return "Введите название добавляемого товара\nДля отмены - /cancel";
        }

        if (CRUDItem == null) {
            return handleNewItemCreation(messageText);
        }

        return handleExistingItemCreation(messageText, telegramId, inlineKeyboardMarkup);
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

    private String handleExistingItemCreation(String messageText, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        String answer = "";

        if (CRUDItem.getCount() == null) {
            answer = parseAndSetCount(messageText);
        } else if (CRUDItem.getPrice() == null) {
            answer = parseAndSetPrice(messageText, inlineKeyboardMarkup);
        } else if (CRUDItem.getCategory() == null) {
            answer = parseAndSetCategory(messageText, telegramId, inlineKeyboardMarkup);
        } else if (CRUDItem.getSubCategory() == null) {
            answer = parseAndSetSubCategory(messageText, telegramId, inlineKeyboardMarkup);
        }

        return answer;
    }

    private String parseAndSetCount(String messageText) {
        return parseInteger(messageText, (count) -> {
            CRUDItem.setCount(count);
            return "Введите цену товара";
        }, "Количество товара должно быть целым числом.");
    }

    private String parseAndSetPrice(String messageText, InlineKeyboardMarkup inlineKeyboardMarkup) {
        return parseInteger(messageText, (price) -> {
            CRUDItem.setPrice(price);
            return getCategoryPrompt(inlineKeyboardMarkup);
        }, "Цена товара должна быть целым числом.");
    }

    private String getCategoryPrompt(InlineKeyboardMarkup inlineKeyboardMarkup) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        for(Category category : Category.values()) {
            ButtonUtil.setButton(rowsInLine, category.name());
        }
        inlineKeyboardMarkup.setKeyboard(rowsInLine);

        return "Выберите категорию товара из представленных ниже:";
    }

    private String parseAndSetCategory(String messageText, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        try {
            Category category = Category.valueOf(messageText.toUpperCase());
            CRUDItem.setCategory(category);
            return handleCategorySelection(category, telegramId, inlineKeyboardMarkup);
        } catch (IllegalArgumentException e) {
            return "Категория введена некорректно.";
        }
    }

    private String handleCategorySelection(Category category, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        if (category == SONY || category == XBOX || category == NINTENDO) {
            List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
            for(SubCategory subCategory : SubCategory.values()) {
                ButtonUtil.setButton(rowsInLine, subCategory.name());
            }
            inlineKeyboardMarkup.setKeyboard(rowsInLine);
            return "Выберите подкатегорию товара из представленных ниже:";
        } else {
            CRUDItem.setType(SERVICE);
            itemService.saveItem(map(CRUDItem));
            String answer = String.format("Товар %s успешно добавлен!", CRUDItem.getName());
            cancel(telegramId, inlineKeyboardMarkup);
            return answer;
        }
    }

    private String parseAndSetSubCategory(String messageText, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        try {
            SubCategory subCategory = SubCategory.valueOf(messageText.toUpperCase());
            CRUDItem.setSubCategory(subCategory);
            CRUDItem.setType(PRODUCT);
            itemService.saveItem(map(CRUDItem));
            String answer = String.format("Товар %s успешно добавлен!", CRUDItem.getName());
            cancel(telegramId, inlineKeyboardMarkup);
            return answer;
        } catch (IllegalArgumentException e) {
            return "Подкатегория введена некорректно.";
        }
    }

    //--------------------------------------------Удаление товара-------------------------------------------------------

    private String deleteItem(String messageText, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);

        if (user.getState() == DEFAULT) {
            List<Item> items = itemService.getAllItems();
            itemService.buildItemsButton(items, inlineKeyboardMarkup, false);
            initiateItemDeletion(user);
            return "Выберите название удаляемого товара\nДля отмены - /cancel";
        }

        return processItemDeletion(messageText, telegramId, inlineKeyboardMarkup);
    }

    private void initiateItemDeletion(AppUser user) {
        user.setState(DELETE_ITEM);
        appUserService.saveAppUser(user);
    }

    private String processItemDeletion(String messageText, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        Item item = itemService.getItemByName(messageText);

        if (item == null) {
            return "Товар с таким именем не найден. Попробуй ещё раз\nДля отмены - /cancel";
        }

        itemService.deleteItem(item);
        cancel(telegramId, inlineKeyboardMarkup);
        return "Товар " + messageText + " успешно удален.";
    }

    //--------------------------------------------Обновление количества товара------------------------------------------

    private String updateCountItem(String messageText, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);

        if (user.getState() == DEFAULT) {
            List<Item> items = itemService.getAllItems();
            itemService.buildItemsButton(items, inlineKeyboardMarkup, false);
            initiateItemUpdate(user);
            return "Выберите обновляемый товар\nДля отмены - /cancel";
        }

        return processItemCountUpdate(messageText, telegramId, inlineKeyboardMarkup);
    }

    private void initiateItemUpdate(AppUser user) {
        user.setState(UPDATE_ITEM);
        appUserService.saveAppUser(user);
    }

    private String processItemCountUpdate(String messageText, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        if (CRUDItem == null) {
            return handleItemSearch(messageText);
        } else {
            return handleCountUpdate(messageText, telegramId, inlineKeyboardMarkup);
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

    private String handleCountUpdate(String messageText, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        return parseInteger(messageText, (count) -> {
            CRUDItem.setPrice(count);
            CRUDItem.setCount(count);
            itemService.saveItem(map(CRUDItem));
            String answer = String.format("Количество товара %s успешно обновлено!", CRUDItem.getName());
            cancel(telegramId, inlineKeyboardMarkup);
            return answer;
        }, "Количество товара должно быть целым числом.");
    }

    //------------------------------------------------------------------------------------------------------------------

    private String ordersHistory(String messageText, long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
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
                    ButtonUtil.setBackButton(inlineKeyboardMarkup, "/cancel");
                    return "Заказы за указанную дату не найдены. Введите другую дату или вернитесь назад в меню";
                } else {
                    cancel(telegramId, inlineKeyboardMarkup);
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
            if (comment == null || comment.isBlank()) comment = "комментарий не добавлен.";
            String orderMsg = "Заказ №" + order.getId() + ":\n" +
                    "Имя заказчика: " + appUser.getFullName() + "\n" +
                    "Наименование товара: " + order.getItemName() + "\n" +
                    "Цена товара: " + order.getPrice() + "₽\n" +
                    "Дата заказа: " + date.format(FORMATTER_DATE_TIME) + "\n" +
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

    private String cancel(long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        AppUser user = appUserService.getAppUserByTelegramId(telegramId);
        AppUserState state = user.getState();

        List<AppUserState> CRUDStates = List.of(CREATE_ITEM, DELETE_ITEM, UPDATE_ITEM);

        if (CRUDStates.contains(state)) {
            user.setState(DEFAULT);
            appUserService.saveAppUser(user);
            CRUDItem = null;
            return showItem(inlineKeyboardMarkup);
        } else if (state == CHECK_HISTORY) {
            user.setState(DEFAULT);
            appUserService.saveAppUser(user);
            return startCommandReceived(telegramId, inlineKeyboardMarkup);
        }
        return startCommandReceived(telegramId, inlineKeyboardMarkup);
    }
}

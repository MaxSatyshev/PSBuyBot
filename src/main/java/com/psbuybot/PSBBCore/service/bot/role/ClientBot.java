package com.psbuybot.PSBBCore.service.bot.role;

import com.psbuybot.PSBBCore.mapper.AppUserMapper;
import com.psbuybot.PSBBCore.model.AppUser;
import com.psbuybot.PSBBCore.model.Item;
import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.model.dto.AppUserDto;
import com.psbuybot.PSBBCore.model.enums.Category;
import com.psbuybot.PSBBCore.service.AppUserService;
import com.psbuybot.PSBBCore.service.ItemService;
import com.psbuybot.PSBBCore.service.OrderService;
import com.psbuybot.PSBBCore.service.bot.AbstractBot;
import com.psbuybot.PSBBCore.service.bot.BuyBot;
import com.psbuybot.PSBBCore.util.ButtonUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.psbuybot.PSBBCore.model.enums.AppUserState.*;
import static com.psbuybot.PSBBCore.model.enums.Category.*;
import static com.psbuybot.PSBBCore.model.enums.OrderState.CREATE;
import static com.psbuybot.PSBBCore.model.enums.UserRole.CLIENT;
import static com.psbuybot.PSBBCore.service.impl.AppUserServiceImpl.isNotFinishedRegistration;
import static com.psbuybot.PSBBCore.util.DateTimeUtil.FORMATTER_DATE_TIME;

@Component
@RequiredArgsConstructor
public class ClientBot implements AbstractBot {

    private static final List<Category> productCategory = new ArrayList<>(List.of(SONY, XBOX, NINTENDO));
    private static final List<Category> serviceCategory = new ArrayList<>(List.of(SUBSCRIBE, GAMES));

    @Autowired
    private AppUserService appUserService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private BuyBot buyBot;
    @Autowired
    private ItemService itemService;

    @Override
    public String go(String messageText, long telegramId, Update update, InlineKeyboardMarkup inlineKeyboardMarkup) {
        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);
        String name = update.getMessage().getChat().getFirstName();

        if (appUser == null) {
            return startCommandReceived(telegramId, name);
        } else if (isNotFinishedRegistration(appUser)) {
            return processRegistration(telegramId, messageText, inlineKeyboardMarkup);
        } else if (isInItemNames(messageText)) {
            return createNewOrder(messageText, telegramId, update, inlineKeyboardMarkup);
        } else {
            return switch (messageText) {
                case "/start" -> startCommandReceived(telegramId, name);
                case "/menu" -> showMenu(inlineKeyboardMarkup);
                case "/profile" -> showProfile(telegramId, inlineKeyboardMarkup);
                case "/update" -> showUpdateInfo(inlineKeyboardMarkup);
                case "/update_name" -> showUpdateName(telegramId);
                case "/update_birthday" -> showUpdateBirthday(telegramId);
                case "/update_phone" -> showUpdatePhone(telegramId);
                case "/update_address" -> showUpdateAddress(telegramId);
                case "/balance" -> showBalance(telegramId, inlineKeyboardMarkup);
                case "/history" -> showHistory(telegramId, inlineKeyboardMarkup);
                case "/service" -> showServices(inlineKeyboardMarkup);
                case "/products" -> showProducts(inlineKeyboardMarkup);
                case "/sony" -> showSonyCategory(inlineKeyboardMarkup);
                case "/xbox" -> showXboxCategory(inlineKeyboardMarkup);
                case "/nintendo" -> showNintendoCategory(inlineKeyboardMarkup);
                default -> "Для взаимодействия с магазином пиши /menu";
            };
        }
    }

    private String showUpdateAddress(long telegramId) {
        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);
        appUser.setAddress(null);
        appUser.setState(UPDATE_INFO);
        appUserService.saveAppUser(appUser);
        return "Введите ваш адрес:";
    }

    private String showUpdatePhone(long telegramId) {
        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);
        appUser.setPhoneNumber(null);
        appUser.setState(UPDATE_INFO);
        appUserService.saveAppUser(appUser);
        return "Введите ваш номер телефона, который привязан к телеграмм:";
    }

    private String showUpdateBirthday(long telegramId) {
        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);
        appUser.setBirthdayDate(null);
        appUser.setState(UPDATE_INFO);
        appUserService.saveAppUser(appUser);
        return "Введите вашу дату рождения строго в таком формате - 09-07-2003\n(требуется при продлении подписок на игры):";
    }

    private String showUpdateName(long telegramId) {
        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);
        appUser.setFullName(null);
        appUser.setState(UPDATE_INFO);
        appUserService.saveAppUser(appUser);
        return "Введите ваше ФИО:";
    }

    private String startCommandReceived(long telegramId, String name) {
        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);

        if (appUser == null) {
            AppUserDto appUserDto = AppUserDto.builder()
                    .telegramUserId(telegramId)
                    .role(CLIENT)
                    .balance(0)
                    .state(DEFAULT)
                    .build();
            appUserService.saveAppUser(AppUserMapper.map(appUserDto));
            return "Привет, " + name + "! Пожалуйста, пройди регистрацию.\nВведите ваше ФИО:";
        } else {
            return "Привет, у тебя уже есть учетная запись, поздравляю!\nДля взаимодействия с магазином пиши /menu";
        }
    }

    private String processRegistration(long telegramId, String messageText, InlineKeyboardMarkup inlineKeyboardMarkup) {
        AppUser userData = appUserService.getAppUserByTelegramId(telegramId);
        if (userData != null) {
            if (userData.getFullName() == null) {
                userData.setFullName(messageText);
                appUserService.saveAppUser(userData);
                return userData.getState() == UPDATE_INFO
                        ? showProfile(telegramId, inlineKeyboardMarkup)
                        : "Введите ваш номер телефона, который привязан к телеграмм:";
            } else if (userData.getPhoneNumber() == null) {
                userData.setPhoneNumber(messageText);
                appUserService.saveAppUser(userData);
                return userData.getState() == UPDATE_INFO
                        ? showProfile(telegramId, inlineKeyboardMarkup)
                        : "Введите вашу дату рождения строго в таком формате - 09-07-2003\n(требуется при продлении подписок на игры):";
            } else if (userData.getBirthdayDate() == null) {
                LocalDate date;
                try {
                    int[] numsOfDates = Arrays.stream(messageText.split("-")).mapToInt(Integer::parseInt).toArray();
                    date = LocalDate.of(numsOfDates[2], numsOfDates[1], numsOfDates[0]);
                } catch (Exception ex) {
                    return "Дата введена некорректно, попробуйте ещё раз";
                }
                userData.setBirthdayDate(date);
                appUserService.saveAppUser(userData);
                return userData.getState() == UPDATE_INFO
                        ? showProfile(telegramId, inlineKeyboardMarkup)
                        : "Введите ваш адрес:";
            } else if (userData.getAddress() == null) {
                userData.setAddress(messageText);
                appUserService.saveAppUser(userData);
                return userData.getState() == UPDATE_INFO
                        ? showProfile(telegramId, inlineKeyboardMarkup)
                        : "Регистрация завершена. Для использования бота введите команду /menu";
            }
        }
        return "Для использования бота введите команду /menu";
    }

    private boolean isInItemNames(String messageText) {
        List<Item> items = itemService.getAllItems();
        return items.stream()
                .map(Item::getName)
                .anyMatch(messageText::equals);
    }

    private String createNewOrder(String messageText, long telegramId, Update update, InlineKeyboardMarkup inlineKeyboardMarkup) {
        Item item = itemService.getItemByName(messageText);

        Order order = Order.builder()
                .telegramUserId(telegramId)
                .itemType(item.getType())
                .itemName(item.getName())
                .state(CREATE)
                .price(item.getPrice())
                .date(LocalDateTime.now(ZoneId.of("UTC+3")))
                .build();
        orderService.saveOrder(order);

        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);
        appUser.setState(MAKING_ORDER);
        appUserService.saveAppUser(appUser);

        return buyBot.go(messageText, telegramId, update, inlineKeyboardMarkup);
    }

    private String showMenu(InlineKeyboardMarkup inlineKeyboardMarkup) {
        ButtonUtil.setMenuButtons(inlineKeyboardMarkup);
        return "Главное меню:";
    }

    private String showProfile(long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        ButtonUtil.setButton(rowsInLine, "Обновить данные профиля", "/update");
        ButtonUtil.setButton(rowsInLine, "Назад", "/menu");
        inlineKeyboardMarkup.setKeyboard(rowsInLine);

        AppUser userData = appUserService.getAppUserByTelegramId(telegramId);
        if (userData != null) {
            if (userData.getState() == UPDATE_INFO) {
                userData.setState(DEFAULT);
                appUserService.saveAppUser(userData);
            }
            return "Ваш профиль:\n" +
                    "Имя: " + userData.getFullName() + "\n" +
                    "Дата рождения: " + userData.getBirthdayDate() + "\n" +
                    "Телефон: " + userData.getPhoneNumber() + "\n" +
                    "Адрес:Ы " + userData.getAddress() + "\n" +
                    "Баланс: " + userData.getBalance() + "₽\n\n" +
                    "Вернуться в меню - /menu";
        } else {
            return "Вы еще не зарегистрированы.";
        }
    }

    private String showUpdateInfo(InlineKeyboardMarkup inlineKeyboardMarkup) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        ButtonUtil.setButton(rowsInLine, "имя", "/update_name");
        ButtonUtil.setButton(rowsInLine, "дату рождения", "/update_birthday");
        ButtonUtil.setButton(rowsInLine, "номер телефона", "/update_phone");
        ButtonUtil.setButton(rowsInLine, "адрес", "/update_address");
        ButtonUtil.setButton(rowsInLine, "Назад", "/menu");
        inlineKeyboardMarkup.setKeyboard(rowsInLine);
        return "Обновить...";
    }

    private String showBalance(long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        ButtonUtil.setBackButton(inlineKeyboardMarkup, "/menu");

        AppUser userData = appUserService.getAppUserByTelegramId(telegramId);
        return "Ваш текущий баланс:" + userData.getBalance() + "₽\nПополнить через СБП или Перевод.";
    }

    private String showHistory(long telegramId, InlineKeyboardMarkup inlineKeyboardMarkup) {
        ButtonUtil.setBackButton(inlineKeyboardMarkup, "/menu");

        StringBuilder sb = new StringBuilder();
        List<Order> orders = orderService.getAllOrdersByTelegramId(telegramId);

        sb.append("История заказов:\n");
        for (Order order : orders) {
            sb.append(order.getDate().format(FORMATTER_DATE_TIME) + " | "
                    + order.getItemName() + " - " + order.getPrice() + "₽\n");
        }

        return sb.length() < 20
                ? "Пока что вы ещё ничего не заказывали :)"
                : sb.toString();
    }

    private String showServices(InlineKeyboardMarkup inlineKeyboardMarkup) {
        itemService.buildServiceMessageWithButton(inlineKeyboardMarkup);
        return "Для оформления заказа выберите нужную услугу:\n";
    }

    private String showProducts(InlineKeyboardMarkup inlineKeyboardMarkup) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();

        for(Category category : Category.values()) {
            if (productCategory.contains(category))
                ButtonUtil.setButtonWithCall(rowsInLine, category.name());
        }

        ButtonUtil.setButton(rowsInLine, "Назад", "/menu");
        inlineKeyboardMarkup.setKeyboard(rowsInLine);

        return "Выберите нужный пункт меню:";
    }

    private String showSonyCategory(InlineKeyboardMarkup inlineKeyboardMarkup) {
        itemService.buildSonyMessageWithButton(inlineKeyboardMarkup);
        return "Для оформления заказа выберите нужный товар:\n";
    }

    private String showXboxCategory(InlineKeyboardMarkup inlineKeyboardMarkup) {
        itemService.buildXboxMessageWithButton(inlineKeyboardMarkup);
        return "Для оформления заказа выберите нужный товар:\n";
    }

    private String showNintendoCategory(InlineKeyboardMarkup inlineKeyboardMarkup) {
        itemService.buildNintendoMessageWithButton(inlineKeyboardMarkup);
        return "Для оформления заказа выберите нужный товар:\n";
    }
}

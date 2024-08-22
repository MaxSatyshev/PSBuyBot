package com.psbuybot.PSBBCore.service.bot.role;

import com.psbuybot.PSBBCore.mapper.AppUserMapper;
import com.psbuybot.PSBBCore.model.AppUser;
import com.psbuybot.PSBBCore.model.Item;
import com.psbuybot.PSBBCore.model.Order;
import com.psbuybot.PSBBCore.model.dto.AppUserDto;
import com.psbuybot.PSBBCore.model.enums.Category;
import com.psbuybot.PSBBCore.model.enums.SubCategory;
import com.psbuybot.PSBBCore.service.AppUserService;
import com.psbuybot.PSBBCore.service.ItemService;
import com.psbuybot.PSBBCore.service.OrderService;
import com.psbuybot.PSBBCore.service.bot.AbstractBot;
import com.psbuybot.PSBBCore.service.bot.BuyBot;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

import static com.psbuybot.PSBBCore.model.enums.AppUserState.DEFAULT;
import static com.psbuybot.PSBBCore.model.enums.AppUserState.MAKING_ORDER;
import static com.psbuybot.PSBBCore.model.enums.Category.*;
import static com.psbuybot.PSBBCore.model.enums.OrderState.CREATE;
import static com.psbuybot.PSBBCore.model.enums.UserRole.CLIENT;
import static com.psbuybot.PSBBCore.service.impl.AppUserServiceImpl.isNotFinishedRegistration;

@Component
@RequiredArgsConstructor
public class ClientBot implements AbstractBot {

    @Autowired
    private AppUserService appUserService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private BuyBot buyBot;
    @Autowired
    private ItemService itemService;

    @Override
    public String go(String messageText, long telegramId, Update update) {
        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);
        String name = update.getMessage().getChat().getFirstName();

        if (appUser == null) {
            return startCommandReceived(telegramId, name);
        } else if (isNotFinishedRegistration(appUser)) {
            return processRegistration(telegramId, messageText);
        } else if (isInItemNames(messageText)) {
            return createNewOrder(messageText, telegramId, update);
        } else {
            return switch (messageText) {
                case "/start" -> startCommandReceived(telegramId, name);
                case "/menu" -> showMenu();
                case "/profile" -> showProfile(telegramId);
                case "/balance" -> showBalance(telegramId);
                case "/history" -> showHistory(telegramId);
                case "/service" -> showServices(telegramId);
                case "/products" -> showProducts(telegramId);
                case "/sony" -> showSonyCategory();
                case "/xbox" -> showXboxCategory();
                case "/nintendo" -> showNintendoCategory();
                default -> "Для взаимодействия с магазином пиши /menu";
            };
        }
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

    private String processRegistration(long telegramId, String messageText) {
        AppUser userData = appUserService.getAppUserByTelegramId(telegramId);
        if (userData != null) {
            if (userData.getFullName() == null) {
                userData.setFullName(messageText);
                appUserService.saveAppUser(userData);
                return "Введите ваш номер телефона:";
            } else if (userData.getPhoneNumber() == null) {
                userData.setPhoneNumber(messageText);
                appUserService.saveAppUser(userData);
                return "Введите вашу дату рождения строго в таком формате - 2003-07-09\n(требуется при продлении подписок на игры):";
            } else if (userData.getBirthdayDate() == null) {
                LocalDate date;
                try {
                    date = LocalDate.parse(messageText);
                } catch (DateTimeParseException ex) {
                    return "Дата введена некорректно, попробуйте ещё раз";
                }
                userData.setBirthdayDate(date);
                appUserService.saveAppUser(userData);
                return "Введите ваш адрес:";
            } else if (userData.getAddress() == null) {
                userData.setAddress(messageText);
                appUserService.saveAppUser(userData);
                return "Регистрация завершена. Для использования бота введите команду /menu";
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

    private String createNewOrder(String messageText, long telegramId, Update update) {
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

        return buyBot.go(messageText, telegramId, update);
    }

    private String showMenu() {
        return """
                Главное меню:
                1. Мой профиль - /profile
                2. Пополнить баланс - /balance
                3. История заказов - /history
                4. Товары - /products
                5. Услуги - /service""";
    }

    private String showProfile(long telegramId) {
        AppUser userData = appUserService.getAppUserByTelegramId(telegramId);
        if (userData != null) {
            return "Ваш профиль:\n" +
                    "Имя: " + userData.getFullName() + "\n" +
                    "Дата рождения: " + userData.getBirthdayDate() + "\n" +
                    "Телефон: " + userData.getPhoneNumber() + "\n" +
                    "Адрес: " + userData.getAddress() + "\n" +
                    "Баланс:" + userData.getBalance() + "₽";
        } else {
            return "Вы еще не зарегистрированы.";
        }
    }

    private String showBalance(long telegramId) {
        AppUser userData = appUserService.getAppUserByTelegramId(telegramId);
        return "Ваш текущий баланс:" + userData.getBalance() + "₽\nПополнить через СБП или Перевод.";
    }

    private String showHistory(long telegramId) {
        StringBuilder sb = new StringBuilder();
        List<Order> orders = orderService.getAllOrderByTelegramId(telegramId);

        sb.append("История заказов:\n");
        for(Order order : orders) {
            sb.append(order.getDate() + " | " + order.getItemName() + " - " + order.getPrice() + "₽\n");
        }

        return sb.toString();
    }

    private String showServices(long telegramId) {

        return """
                Для оформления заказа выберите нужный товар:
                1. PlayStation Plus
                2. Xbox Game Pass
                3. Nintendo Online
                4. Игры по запросу""";
    }

    private String buy(long telegramId) {
        return null;
    }

    private String showProducts(long telegramId) {
        return """
                Выберите нужный пункт меню:
                1. PlayStation /sony
                2. Xbox /xbox
                3. Nintendo /nintendo""";
    }

    private String showSonyCategory() {
        StringBuilder sb = new StringBuilder();
            List<Item> items = itemService.getAllItemsByCategory(Sony);

        sb.append("Для оформления заказа выберите нужный товар:\n\n");
        sb.append("----------Sony----------");
        buildItemsMessage(sb, items);

        return sb.toString();
    }

    private String showXboxCategory() {
        StringBuilder sb = new StringBuilder();
        List<Item> items = itemService.getAllItemsByCategory(Xbox);

        sb.append("Для оформления заказа выберите нужный товар:\n\n");
        sb.append("----------Xbox----------");
        buildItemsMessage(sb, items);

        return sb.toString();
    }

    private String showNintendoCategory() {
        StringBuilder sb = new StringBuilder();
        List<Item> items = itemService.getAllItemsByCategory(Nintendo);

        sb.append("Для оформления заказа выберите нужный товар:\n\n");
        sb.append("----------Nintendo----------");
        buildItemsMessage(sb, items);

        return sb.toString();
    }

    private void buildItemsMessage(StringBuilder sb, List<Item> items) {
        SubCategory currentSubCategory = null;
        items.sort(Comparator.comparing(Item::getSubCategory));
        for (Item item : items) {
            // Проверяем смену категории
            if (!item.getSubCategory().equals(currentSubCategory)) {
                currentSubCategory = item.getSubCategory();
                sb.append("\n");
            }

            // Добавляем информацию об элементе
            appendItemInfo(sb, item);
        }
    }

    private void appendItemInfo(StringBuilder sb, Item item) {
        sb.append(item.getName())
                .append(": ")
                .append(item.getCount())
                .append(" шт. ")
                .append(item.getPrice())
                .append(" ₽\n");
    }
}

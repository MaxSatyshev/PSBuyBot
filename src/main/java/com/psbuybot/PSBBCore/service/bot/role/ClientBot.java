package com.psbuybot.PSBBCore.service.bot.role;

import com.psbuybot.PSBBCore.mapper.AppUserMapper;
import com.psbuybot.PSBBCore.model.AppUser;
import com.psbuybot.PSBBCore.model.enums.UserRole;
import com.psbuybot.PSBBCore.model.dto.AppUserDto;
import com.psbuybot.PSBBCore.service.AppUserService;
import com.psbuybot.PSBBCore.service.bot.AbstractRoleBot;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Component
@RequiredArgsConstructor
public class ClientBot implements AbstractRoleBot {

    @Autowired
    private AppUserService appUserService;

    @Override
    public String go(String messageText, long telegramId, Update update) {
        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);
        String name = update.getMessage().getChat().getFirstName();

        if (appUser == null) {
            return startCommandReceived(telegramId, name);
        } else if (isNotFinishedRegistration(appUser)) {
            return processRegistration(telegramId, messageText);
        } else {
            return switch (messageText) {
                case "/start" -> startCommandReceived(telegramId, name);
                case "/menu" -> showMenu(telegramId);
                case "/profile" -> showProfile(telegramId);
                case "/balance" -> showBalance(telegramId);
                case "/history" -> showHistory(telegramId);
                case "/service" -> showServices(telegramId);
                case "/products" -> showProducts(telegramId);
                default -> "Для взаимодействия с магазином пиши /menu";
            };
        }
    }

    private boolean isNotFinishedRegistration(AppUser appUser) {
        return appUser.getFullName() == null
                || appUser.getPhoneNumber() == null
                || appUser.getAddress() == null
                || appUser.getBirthdayDate() == null;
    }

    private String startCommandReceived(long telegramId, String name) {
        AppUser appUser = appUserService.getAppUserByTelegramId(telegramId);

        if(appUser == null) {
            AppUserDto appUserDto = AppUserDto.builder()
                    .telegramUserId(telegramId)
                    .role(UserRole.CLIENT)
                    .balance(0)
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

    private String showMenu(long telegramId) {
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
        return """
                История заказов:
                18.09 | Подписка PS Plus Deluxe 1 месяц - 249₽
                16.08 | Подписка Xbox Ultimate GamePass 1 месяц - 399₽
                """;
    }

    private String showServices(long telegramId) {
        return """
                Выберите нужный пункт меню:
                1. PlayStation Plus
                2. Xbox Game Pass
                3. Nintendo Online
                4. Игры по запросу""";
    }

    private String showProducts(long telegramId) {
        return """
                Выберите нужный пункт меню:
                1. PlayStation
                2. Xbox
                3. Nintendo""";
    }
}

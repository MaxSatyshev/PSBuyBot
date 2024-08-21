package com.psbuybot.PSBBCore.service;

import com.psbuybot.PSBBCore.model.AppUser;

public interface AppUserService {
    void saveAppUser(AppUser appUser);
    AppUser getAppUserByTelegramId(Long telegramId);
}

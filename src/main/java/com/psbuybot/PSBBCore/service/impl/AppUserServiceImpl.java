package com.psbuybot.PSBBCore.service.impl;

import com.psbuybot.PSBBCore.model.AppUser;
import com.psbuybot.PSBBCore.repository.AppUserRepository;
import com.psbuybot.PSBBCore.service.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppUserServiceImpl implements AppUserService {

    @Autowired
    AppUserRepository appUserRepository;

    @Override
    public void saveAppUser(AppUser appUserDto) {
        appUserRepository.save(appUserDto);
    }

    @Override
    public AppUser getAppUserByTelegramId(Long telegramId) {
        return appUserRepository.findAppUserByTelegramUserId(telegramId);
    }

    public static boolean isNotFinishedRegistration(AppUser appUser) {
        return appUser == null
                || appUser.getFullName() == null
                || appUser.getPhoneNumber() == null
                || appUser.getAddress() == null
                || appUser.getBirthdayDate() == null;
    }
}

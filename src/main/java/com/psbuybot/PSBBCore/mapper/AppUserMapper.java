package com.psbuybot.PSBBCore.mapper;

import com.psbuybot.PSBBCore.model.AppUser;
import com.psbuybot.PSBBCore.model.dto.AppUserDto;
import lombok.experimental.UtilityClass;

@UtilityClass
public class AppUserMapper {

    public static AppUser map(AppUserDto appUserDto) {
        return AppUser.builder()
                .telegramUserId(appUserDto.getTelegramUserId())
                .fullName(appUserDto.getFullName())
                .phoneNumber(appUserDto.getPhoneNumber())
                .birthdayDate(appUserDto.getBirthdayDate())
                .role(appUserDto.getRole())
                .address(appUserDto.getAddress())
                .balance(appUserDto.getBalance())
                .state(appUserDto.getState())
                .build();
    }
}

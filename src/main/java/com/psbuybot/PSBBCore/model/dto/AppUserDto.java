package com.psbuybot.PSBBCore.model.dto;

import com.psbuybot.PSBBCore.model.enums.AppUserState;
import com.psbuybot.PSBBCore.model.enums.UserRole;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@EqualsAndHashCode
@SuperBuilder
@Data
@RequiredArgsConstructor
public class AppUserDto {
    private Long telegramUserId;
    private UserRole role;
    private String fullName;
    private String address;
    private String phoneNumber;
    private LocalDate birthdayDate;
    private Integer balance;
    private AppUserState state;
}

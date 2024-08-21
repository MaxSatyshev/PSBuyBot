package com.psbuybot.PSBBCore.model;

import com.psbuybot.PSBBCore.model.enums.AppUserState;
import com.psbuybot.PSBBCore.model.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "telegram_user_id")
    private Long telegramUserId;

    @Column(name = "role")
    @Enumerated(value = EnumType.STRING)
    private UserRole role;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "address")
    private String address;

    @Column(name = "birthday_date")
    private LocalDate birthdayDate;

    @Column(name = "balance")
    private Integer balance;

    @Column(name = "state")
    @Enumerated(value = EnumType.STRING)
    private AppUserState state;
}

package com.psbuybot.PSBBCore.repository;

import com.psbuybot.PSBBCore.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    AppUser findAppUserById(Long id);
    AppUser findAppUserByTelegramUserId(Long id);
}

package com.spear.avipoker.security;


import java.util.Optional;

import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

/**
 * Implementation of AuditorAware based on Spring Security.
 */
@Component
public class SpringSecurityAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        String login = SecurityUtils.getCurrentUserLogin();
        if (login == null || login.isEmpty())
            return Optional.of("system");
        else
            return Optional.of(login);

    }
}

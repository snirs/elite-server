package com.spear.avipoker.domain;

import java.security.Principal;

/**
 * Custom Principal class which is used for anonymous user sessions in Websocket connection
 * // https://mokkappsdev.medium.com/sending-message-to-specific-anonymous-user-on-spring-websocket-d0fa78d48c24
 */
public class StompPrincipal implements Principal {
    private String name;

    public StompPrincipal(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
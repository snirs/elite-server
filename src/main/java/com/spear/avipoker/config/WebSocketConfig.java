package com.spear.avipoker.config;

import com.spear.avipoker.repository.UserRepository;
import com.spear.avipoker.security.jwt.TokenProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

@Configuration
@EnableWebSocketMessageBroker

public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final TokenProvider tokenProvider;
    private final UserRepository userRepository;

    public WebSocketConfig(TokenProvider tokenProvider, UserRepository userRepository) {
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue");
        config.setApplicationDestinationPrefixes("/app");

    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {


        registry.addEndpoint("/my-ws")
                .setAllowedOrigins("*")
                .setHandshakeHandler(new WebSocketHandshakeHandler(tokenProvider, userRepository))
               // .addInterceptors(new  )
                .withSockJS();
                
        // Add direct WebSocket endpoint without SockJS for testing
        registry.addEndpoint("/my-ws-direct")
                .setAllowedOrigins("*")
                .setHandshakeHandler(new WebSocketHandshakeHandler(tokenProvider, userRepository));

    }


    @Bean
    public ServerEndpointExporter serverEndpoint() {
        return new ServerEndpointExporter();
    }


}


package com.spear.avipoker.config;

// https://mokkappsdev.medium.com/sending-message-to-specific-anonymous-user-on-spring-websocket-d0fa78d48c24


//import de.mokkapps.websocketanonymousmessagesdemo.model.StompPrincipal;
import com.spear.avipoker.domain.StompPrincipal;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.repository.UserRepository;
import com.spear.avipoker.security.jwt.TokenProvider;
import com.spear.avipoker.service.UserService;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeFailureException;
import org.springframework.web.socket.server.HandshakeHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;
import java.util.Optional;

/**
 * Created by Igor on 26/12/2020.
 */
//komponenta koja ga registruje mu prosledjuje Bean TokenProvider i userRepository
public class WebSocketHandshakeHandler extends DefaultHandshakeHandler {

    private TokenProvider tokenProvider;
    private UserRepository userRepository;

    public static String WEB_SOCKET_TOKEN_HEADER_PREFIX = "Bearer=";
    public static String WEB_SOCKET_TOKEN_HEADER_= "cookie";//tako mora, specifikacija ne dozvoljava druge headere

    private final String NOT_ALLOWED = "Not allowed";


    public WebSocketHandshakeHandler(TokenProvider tokenProvider, UserRepository userRepository){
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
    }

    @Override
    protected Principal determineUser(ServerHttpRequest request,
                                      WebSocketHandler wsHandler,
                                      Map<String, Object> attributes) {

        String token = null;
        
        // First try to get token from cookie header (preferred method for Unity)
        if (request.getHeaders().containsKey(WEB_SOCKET_TOKEN_HEADER_)) {
            token = request.getHeaders().getFirst(WEB_SOCKET_TOKEN_HEADER_).replace(WEB_SOCKET_TOKEN_HEADER_PREFIX,"");
        }
        
        // Fallback: try to get token from query parameter (for browser WebSocket compatibility)
        if (token == null || !StringUtils.hasText(token)) {
            String queryString = request.getURI().getQuery();
            if (queryString != null && queryString.contains("token=")) {
                token = queryString.substring(queryString.indexOf("token=") + "token=".length());
                // Remove any other query parameters if present
                if (token.contains("&")) {
                    token = token.substring(0, token.indexOf("&"));
                }
            }
        }

        if (token == null || !StringUtils.hasText(token)) {
            throw new HandshakeFailureException("Not allowed");
        }

        if (!tokenProvider.validateToken(token)) {
            throw new HandshakeFailureException("Not allowed");
        }

        Authentication authentication = tokenProvider.getAuthentication(token);
        if (authentication == null) {
            throw new HandshakeFailureException("Not allowed");
        }

        String username = authentication.getName();
        if (username == null) {
            throw new HandshakeFailureException("Not allowed");
        }

        Optional<User> user = userRepository.findOneByLogin(username);
        if (!user.isPresent() || !user.get().getActivated()) {
            throw new HandshakeFailureException("Not allowed");
        }

        // Return StompPrincipal with user's UUID as the name
        return new StompPrincipal(user.get().getUuid().toString());
    }


}

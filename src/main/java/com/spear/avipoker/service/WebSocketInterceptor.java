package com.spear.avipoker.service;

//import org.slf4j.Logger;
//import org.springframework.messaging.Message;
//import org.springframework.messaging.MessageChannel;
//import org.springframework.messaging.simp.stomp.StompCommand;
//import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
//import org.springframework.messaging.support.ChannelInterceptorAdapter;
//import org.springframework.stereotype.Service;
//
///**
// * This is interceptor before message is received preSend. Here we can reject connection by throwing exception
// * There is another interceptor which handles events onConnected and onDisconnected which we can use for logging or monitoring purposes.
// *
// * https://stackoverflow.com/questions/49756686/how-to-intercept-connection-and-subscription-with-spring-stomp
// *
// * Created by Igor on 9/17/19.
// */
//
//@Service
//public class WebSocketInterceptor extends ChannelInterceptorAdapter {
//
//    private static Logger logger = org.slf4j.LoggerFactory.getLogger(WebSocketInterceptor.class);
//
//
//    public WebSocketInterceptor() {
//    }
//
//
//    /**
//     * Interpects WebSocket messages, and prevents connecting for users without active session
//     * User IP is not available here, to implement ip check read this https://stackoverflow.com/questions/22880055/jsr-356-websockets-with-tomcat-how-to-limit-connections-within-single-ip-addre
//     * @param message
//     * @param channel
//     * @return
//     */
//    @Override
//    public Message<?> preSend(Message<?> message, MessageChannel channel) {
//
//        logger.trace("Web socket message received: " + message.toString());
//
//        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(message);
//
//        if (StompCommand.CONNECT.equals(headerAccessor.getCommand())) {
//
//            if (headerAccessor.containsNativeHeader("token")){
//
////                try {
////
////                    String sid = headerAccessor.getFirstNativeHeader("token");
////
////                    UserSessionProvider userSessionProvider = userSessionProviderResolver.getSessionProviderBySessionUuid(sid);
////
////                    userSessionProvider.verifySession(sid, null);
////                }
////                catch  (Exception ex) {
////                    throw new IllegalArgumentException("Not allowed");
////                }
//
//                return message;
//            }
//            else {
//                throw new IllegalArgumentException("Not allowed");
//            }
//
//        }
//        else {
//
//        }
//
//        return message;
//    }
//}

package com.dashboard.SOFFT.Dashboard.filters;

import org.springframework.lang.Nullable;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.dashboard.SOFFT.Dashboard.services.JwtService;
import com.dashboard.SOFFT.Dashboard.services.UserManagmentService;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ITopicService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final UserManagmentService userManagmentService;
    private final ITopicService topicService;

    @SuppressWarnings("null")
    @Override
    @Nullable
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");
            System.out.print(authHeader);
            if (authHeader != null && authHeader.startsWith("Bearer")) {

                String token = authHeader.substring(7);
                String userEmail = jwtService.extractUserName(token);

                if (userEmail != null) {
                    UserDetails userDetails = userManagmentService.userDetailsService().loadUserByUsername(userEmail);

                    if (jwtService.isTokenValid(token, userDetails)) {
                        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(userDetails,
                                null, userDetails.getAuthorities());
                        accessor.setUser(auth);
                    }
                }
            }
            String topic = accessor.getFirstNativeHeader("Topic");
            System.out.print(topic);
            accessor.getSessionAttributes().put("Prompt", topicService.getTopic(topic));
        }
        return message;

    }

}

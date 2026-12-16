
package com.industrial.industrial_automation.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig
        implements WebSocketMessageBrokerConfigurer {

    // Register WebSocket connection endpoint
    @Override
    public void registerStompEndpoints(
            StompEndpointRegistry registry
    ) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns(
                        "http://localhost:3000",
                        "http://localhost:5173"
                );
    }

    // Configure message broker
    @Override
    public void configureMessageBroker(
            MessageBrokerRegistry registry
    ) {

        // Messages sent from clients to Spring controllers
        registry.setApplicationDestinationPrefixes("/app");

        // Topics clients can subscribe to
        registry.enableSimpleBroker("/topic");
    }
}

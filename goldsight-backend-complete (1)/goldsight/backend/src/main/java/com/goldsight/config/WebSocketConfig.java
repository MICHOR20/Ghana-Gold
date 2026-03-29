package com.goldsight.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocketConfig — STOMP over WebSocket for real-time alert delivery.
 *
 * Frontend connects to: ws://localhost:8080/ws
 * Subscribe to alerts:  /topic/alerts
 * Subscribe to region:  /topic/alerts/{region}
 *
 * Frontend example (SockJS + stomp.js):
 *   const client = new Client({ brokerURL: 'ws://localhost:8080/ws' });
 *   client.onConnect = () => client.subscribe('/topic/alerts', msg => console.log(msg));
 *   client.activate();
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // In-memory broker for topic and user-specific queues
        registry.enableSimpleBroker("/topic", "/queue");
        // Prefix for messages going TO the server (app-level destinations)
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();   // SockJS fallback for browsers without native WS
    }
}

package wimi.wimilinemarket.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Prefijo para los mensajes que van hacia el cliente (Flutter)
        config.enableSimpleBroker("/topic");
        // Prefijo para los mensajes que vienen del cliente (opcional)
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Punto de conexión (Endpoint)
        registry.addEndpoint("/ws-wimi")
                .setAllowedOriginPatterns("*"); // Permite conexiones externas
        // .withSockJS(); // ⚠️ NO USAR SockJS si usamos stomp_dart_client en Flutter directo
    }
}
package com.deliverytech.delivery_api.config;

import com.deliverytech.delivery_api.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Importe
import org.springframework.security.crypto.password.PasswordEncoder;   // Importe

@Configuration
public class ApplicationConfig {

    private final CustomUserDetailsService userDetailsService;

    // A injeção do PasswordEncoder aqui foi removida do construtor
    public ApplicationConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(passwordEncoder()); // Chama o método do bean
        authProvider.setUserDetailsService(userDetailsService);
        return authProvider;
    }

    // O BEAN FOI MOVIDO PARA CÁ
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
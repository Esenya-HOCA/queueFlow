
package com.queueflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class GuvenlikYapilandirmasi {

    @Bean
    SecurityFilterChain guvenlikFiltreZinciri(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/calendar",
                                "/calendar/book",
                                "/calendar/*/cancel",
                                "/business-calendar",
                                "/business-calendar/**"
                        ).permitAll()
                        .anyRequest().denyAll()
                )
                .build();
    }

    @Bean
    PasswordEncoder parolaKodlayici() {
        return new BCryptPasswordEncoder();
    }
}

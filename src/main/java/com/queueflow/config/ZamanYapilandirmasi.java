package com.queueflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Clock;

@Configuration
public class ZamanYapilandirmasi {
    @Bean
    Clock saat() { return Clock.systemUTC(); }
}







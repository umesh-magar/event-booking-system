package com.umesh.eventbooking.payment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
@Configuration
public class HttpClientConfig {
    @Bean
    public RestClient.Builder resClientBuilder(){
        return RestClient.builder();
    }

}

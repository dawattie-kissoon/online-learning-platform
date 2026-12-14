
package com.onlinelearning.online_learning_platform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    // Create a RestTemplate bean for communicating with the microservice
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

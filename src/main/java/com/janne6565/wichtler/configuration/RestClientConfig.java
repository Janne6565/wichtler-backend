package com.janne6565.wichtler.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    /** Used for the Authentik token exchange and userinfo calls. */
    @Bean
    public RestClient oAuthRestClient() {
        return RestClient.builder().build();
    }
}

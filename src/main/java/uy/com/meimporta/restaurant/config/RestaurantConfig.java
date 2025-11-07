package uy.com.meimporta.restaurant.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "restaurant")
public class RestaurantConfig {
    private String baseUrl;
    private PlatformData platform;
}
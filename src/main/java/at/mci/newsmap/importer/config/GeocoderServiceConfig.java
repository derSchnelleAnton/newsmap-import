package at.mci.newsmap.importer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeocoderServiceConfig {
    @Value("${mapbox.api.key}")
    private String apiKey;

    @Value("${mapbox.api.base-url}")
    private String baseUrl;

    @Bean("geocoderServiceBaseUrl")
    public String baseUrl() {
        return baseUrl;
    }

    @Bean("geocoderServiceApiKey")
    public String apiKey() {
        return apiKey;
    }

}

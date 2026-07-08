package at.mci.newsmap.importer.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ImporterConfig {

    @Bean("newsApiBaseUrl")
    public String newsApiBaseUrl() {
        return "https://newsapi.org";
    }

    @Bean("newsApiRestClient")
    public RestClient newsApiRestclient(@Qualifier("newsApiBaseUrl") String baseUrl) {
        return RestClient.builder()
            .baseUrl(baseUrl)
            .build();
    }
    
    @Value("${news.api.key}")
    private String newsApiKey;

    @Bean(name = "newsApiKey")
    public String newsApiKey() {
        return newsApiKey;
    }

    @Bean(name = "expirationHoursUrl")
    public Long expoirationHoursUrl() {
        return 24L * 3;
    }
}

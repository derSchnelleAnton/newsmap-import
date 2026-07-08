package at.mci.newsmap.importer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LLMConfig {
    @Value("${mistral.api.key}")
    private String mistralApiKey;

    @Bean("mistralApiKey")
    public String mistralApiKey() {
        return mistralApiKey;
    }

    @Value("${mistral.api.base-url}")
    private String mistralBaseUrl;

    @Bean("mistralBaseUrl")
    public String mistralBaseUrl() {
        return mistralBaseUrl;
    }

    
    @Value("${mistral.api.extractor-agent.id}")
    private String extractorAgentId;

    @Bean("extractorAgentId")
    public String extractorAgentId() {
        return extractorAgentId;
    }

    @Value("${mistral.api.extractor-agent.version}")
    private Integer extractorAgentVersion;

    @Bean("extractorAgentVersion")
    public Integer extractorAgentVersion() {
        return extractorAgentVersion;
    }


    @Value("${mistral.api.grouper-agent.id}")
    private String grouperAgentId;

    @Bean("grouperAgentId")
    public String grouperAgentId() {
        return grouperAgentId;
    }

    @Value("${mistral.api.grouper-agent.version}")
    private Integer grouperAgentVersion;

    @Bean("grouperAgentVersion")
    public Integer grouperAgentVersion() {
        return grouperAgentVersion;
    }


    @Value("${mistral.api.geocoder-agent.id}")
    private String geocoderAgentId;

    @Bean("geocoderAgentId")
    public String geocoderAgentId() {
        return geocoderAgentId;
    }

    @Value("${mistral.api.geocoder-agent.version}")
    private Integer geocoderAgentVersion;

    @Bean("geocoderAgentVersion")
    public Integer geocoderAgentVersion() {
        return geocoderAgentVersion;
    }
}

package at.mci.newsmap.importer.config;

import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SupportConfig {

  @Bean
  JaroWinklerSimilarity similarity() {
    return new JaroWinklerSimilarity();
  }

}

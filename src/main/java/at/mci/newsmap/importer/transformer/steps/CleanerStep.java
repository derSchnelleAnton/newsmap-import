package at.mci.newsmap.importer.transformer.steps;

import java.util.concurrent.CompletableFuture;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

import at.mci.newsmap.importer.ArticleWrapper;
import at.mci.newsmap.importer.transformer.Transforms;

@Slf4j
@NoArgsConstructor
@Component
public class CleanerStep implements Transforms<ArticleWrapper> {

    @Override
    public CompletableFuture<ArticleWrapper> transform(ArticleWrapper wrapper) {
        String importRaw = wrapper.getImportedData();
        String importClean = Jsoup
          .clean(importRaw, Safelist.none())
          .replaceAll("\\s+", " ").trim();

        wrapper.setImportedData(importClean);

        log.info(
            "[{}] >> PASSED >> cleaned text: '{}'{}",
            wrapper.getId().toString(),
            importClean.substring(0, Math.min(50, importClean.length())),
            importClean.length() >= 50 ? " [... + " + (importClean.length() - 50) + "]": ""
        );

        return CompletableFuture.completedFuture(wrapper);
    }
}

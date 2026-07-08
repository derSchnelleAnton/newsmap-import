package at.mci.newsmap.importer;

import java.time.Instant;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

import at.mci.newsmap.importer.data.entity.Article;
import at.mci.newsmap.importer.transformer.Transforms;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ArticleWrapper {

    @Builder.Default
    private final UUID id = UUID.randomUUID();

    private String importedData;

    private Article article;

    @Builder.Default
    private String rawLocationData = null;

    @Builder.Default
    private Queue<Transforms<ArticleWrapper>> transformationSteps = new ConcurrentLinkedQueue<>();

    @Builder.Default
    private Boolean burn = false;

    @Builder.Default
    private Instant created = Instant.now();

    public boolean isFinished() {
        return transformationSteps.isEmpty();
    }
}

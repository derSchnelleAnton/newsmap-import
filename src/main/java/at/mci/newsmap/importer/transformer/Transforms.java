package at.mci.newsmap.importer.transformer;

import org.springframework.scheduling.annotation.Async;

import java.util.concurrent.CompletableFuture;

@FunctionalInterface
public interface Transforms<T> {

    @Async
    public CompletableFuture<T> transform(T item);

}

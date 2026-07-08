package at.mci.newsmap.importer.importer;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import at.mci.newsmap.importer.ArticleWrapper;
import at.mci.newsmap.importer.service.TransportService;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@NoArgsConstructor
public class Importer implements CompletesWith<ArticleWrapper> {
    private final Queue<ArticleWrapper> articleWrapperQueue = new ConcurrentLinkedQueue<>();
    private TransportService transportService;
    private NewsAPIStrategy newsAPIStrategy;

    @Autowired
    public Importer(
        TransportService transportService,
        NewsAPIStrategy newsAPIStrategy
    ) {
        this.transportService = transportService;
        this.newsAPIStrategy = newsAPIStrategy;
    }

    public void importNewsAPI() {
        newsAPIStrategy.run(this);
    }

    public void importNewsAPI(String query) {
        newsAPIStrategy.setQuery(query);
        newsAPIStrategy.run(this);
    }

    @Scheduled(initialDelay = 4000, fixedDelay = 3000)
    public void pushToQueue() {
        ArticleWrapper wrapper;
        while ((wrapper = articleWrapperQueue.poll()) != null) {
            transportService.enqueue(wrapper, "Importer", "Transformer");
        }
    }

    @Override
    public void onComplete(ArticleWrapper articleWrapper) {
        articleWrapperQueue.offer(articleWrapper);
    }
}
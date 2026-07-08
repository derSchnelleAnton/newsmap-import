package at.mci.newsmap.importer.transformer;

import java.time.Instant;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import at.mci.newsmap.importer.ArticleWrapper;
import at.mci.newsmap.importer.data.entity.Article;
import at.mci.newsmap.importer.data.service.ArticleService;
import at.mci.newsmap.importer.service.TransportService;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class Transformer {

    @Getter
    private final ConcurrentLinkedQueue<ArticleWrapper> pendingQueue = new ConcurrentLinkedQueue<>();

    private TransportService transportService;
    private StepAssembler transformerAssembler;
    private ArticleService articleService;

    @Autowired
    public Transformer(
        TransportService transportService,
        StepAssembler transformerAssembler,
        ArticleService articleService
    ) {
        this.transportService = transportService;
        this.transformerAssembler = transformerAssembler;
        this.articleService = articleService;
    }

    @Scheduled(fixedDelay = 1000)
    public void getTask() {
        if (pendingQueue.size() <= 5) {
            Optional<ArticleWrapper> wrapperOptional =
                transportService.dequeue("Importer", "Transformer");
            if (wrapperOptional.isPresent()) {
                ArticleWrapper wrapper = wrapperOptional.get();
                Queue<Transforms<ArticleWrapper>> transformationSteps =
                    transformerAssembler.getTransformations(wrapper);
                wrapper.setTransformationSteps(transformationSteps);
                pendingQueue.add(wrapper);
            }
        }
    }

    @Scheduled(fixedDelay = (1000 * 1))
    public void processTask() {
        ArticleWrapper wrapper = pendingQueue.poll();

        if (wrapper == null || wrapper.getBurn()) {
            return;
        }

        if (wrapper.isFinished()) {
            persistArticle(wrapper);
            return;
        }

        Transforms<ArticleWrapper> task = wrapper.getTransformationSteps().poll();
        if (task == null) {
            return;
        }
    
        ArticleWrapper transformedWrapper = null;
        try {
            transformedWrapper = task.transform(wrapper).get(300, TimeUnit.SECONDS);

        } catch (TimeoutException e) {
            log.error(
                "[{}] >> FAILED >> TimeoutException raised during transformation. Message: {}",
                wrapper.getId().toString(), e.getMessage()
            );
            wrapper.setBurn(true);
            return;

        } catch(ExecutionException e) {
            log.error(
                "[{}] >> FAILED >> ExecutionException raised during transformation. Message: {}",
                wrapper.getId().toString(), e.getMessage()
            );
            wrapper.setBurn(true);
            return;

        } catch(InterruptedException e) {
            log.error(
                "[{}] >> FAILED >> InterruptedException raised during transformation. Message: {}", 
                wrapper.getId().toString(), e.getMessage()
            );
            wrapper.setBurn(true);
            return;

        } catch(CancellationException e) {
            log.error(
                "[{}] >> FAILED >> CancellationException raised during transformation. Message: {}", 
                wrapper.getId().toString(), e.getMessage()
            );
            wrapper.setBurn(true);
            return;
        }

        pendingQueue.add(transformedWrapper);
    }

    private void persistArticle(ArticleWrapper wrapper) {
        Article article = wrapper.getArticle();
        try {
            articleService.save(article);
            log.info(
                "[{}] >> SAVED >> article with headline '{}' saved. End to end processing time: {} seconds.",
                wrapper.getId().toString(),
                article.getHeadline().length() > 50 ? article.getHeadline().substring(0, 50) + "[...]" : article.getHeadline(),
                Instant.now().getEpochSecond() - wrapper.getCreated().getEpochSecond()
            );
        } catch (IllegalArgumentException e) {
            log.error(
                "[{}] >> DISCARED >> article with headline '{}' discarded. End to end processing time: {} seconds. Reason for error: {}",
                wrapper.getId().toString(),
                article.getHeadline().length() > 50 ? article.getHeadline().substring(0, 50) + "[...]" : article.getHeadline(),
                Instant.now().getEpochSecond() - wrapper.getCreated().getEpochSecond(),
                e.getMessage()
            );
        } catch (RuntimeException e) {
            log.error(
                "[{}] >> DISCARED >> article with headline '{}' discarded. End to end processing time: {} seconds. Reason for error: {}",
                wrapper.getId().toString(),
                article.getHeadline().length() > 50 ? article.getHeadline().substring(0, 50) + "[...]" : article.getHeadline(),
                Instant.now().getEpochSecond() - wrapper.getCreated().getEpochSecond(),
                e.getMessage()
            );  
        }
        return;
    }
}
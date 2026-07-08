package at.mci.newsmap.importer.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;

import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import at.mci.newsmap.importer.ArticleWrapper;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Scope("singleton")
@NoArgsConstructor
public class TransportService {

    private final Map<String, Queue<ArticleWrapper>> queueMap = new HashMap<>();

    public void enqueue(ArticleWrapper articleWrapper, String from, String to) {
        String key = from + to;
        if (!this.queueMap.containsKey(key)) {
            this.queueMap.put(key, new LinkedList<>());
        }
        this.queueMap.get(key).add(articleWrapper);
    }

    public Optional<ArticleWrapper> dequeue(String from, String to) {
        String key = from + to;
        if (!this.queueMap.containsKey(key) || this.queueMap.get(key).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(this.queueMap.get(key).poll());
    }

    public Optional<List<ArticleWrapper>> dequeueAll(String from, String to) {
        String key = from + to;
        if (!this.queueMap.containsKey(key) || this.queueMap.get(key).isEmpty()) {
            return Optional.empty();
        }
        Queue<ArticleWrapper> queue = this.queueMap.get(key);
        ArticleWrapper[] array = queue.toArray(new ArticleWrapper[0]);
        List<ArticleWrapper> list = Arrays.asList(array);
        queue.clear();
        return Optional.of(list);
    }

    @Scheduled(fixedDelay = (1000 * 30))
    void info() {
        boolean print = false;
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, Queue<ArticleWrapper>> entry : queueMap.entrySet()) {
            String key = entry.getKey();
            Queue<ArticleWrapper> queue = entry.getValue();
            
            if (!queue.isEmpty()) {
                b.append("    ").append(key).append(": ").append(queue.size());
                print = true;
            }
        }
        if (print) {
            log.info("[QUEUE STATUS]{}", queueMap.entrySet().isEmpty() ? " <NO QUEUES EXIST>" : b.toString());
        }
    }

}
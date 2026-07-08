package at.mci.newsmap.importer.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import at.mci.newsmap.importer.data.repository.QueryRepository;
import lombok.Getter;

@Service
@Scope("singleton")
public class DuplicateCheckerService {
    private final Map<String, Timestamps> values = new ConcurrentHashMap<>();
    private final QueryRepository queryRepository;
    private Set<String> urlsCache = null;

    @Autowired
    public DuplicateCheckerService(QueryRepository queryRepository) {
        this.queryRepository = queryRepository;
        this.urlsCache = loadUrls();
    }

    private Set<String> loadUrls() {
        List<Map<String, Object>> articlesAndUrls =
            queryRepository.queryForList("SELECT article.id, article.url FROM article");
        return articlesAndUrls.stream()
            .map(item ->
                (item == null || item.get("url") == null) ? null : String.valueOf(item.get("url"))
            )
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
    }

    public boolean hasBeenProcessedStrict(String key) {
        return !urlsCache.add(key);
    }

    public Boolean hasBeenProcessed(String key) {
        String cleanKey = key.toLowerCase().trim();
        if (values.containsKey(cleanKey)) {
            Timestamps entry = values.get(cleanKey);
            return Instant.now().compareTo(entry.getExpirationDate()) < 0;
        } else {
            return false;
        }
    }

    public void setEntry(String key, Instant expirationDate) {
        String cleanKey = key.toLowerCase().trim();
        Timestamps entry = new Timestamps(Instant.now(), expirationDate);
        values.put(cleanKey, entry);
    }

    @Getter
    private class Timestamps {
        public Timestamps(Instant createdDate, Instant expirationDate) {
            this.createdDate = createdDate;
            this.expirationDate = expirationDate;
        }
        private final Instant createdDate;
        private final Instant expirationDate;
    }

}

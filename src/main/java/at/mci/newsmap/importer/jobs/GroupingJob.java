
package at.mci.newsmap.importer.jobs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import at.mci.newsmap.importer.data.entity.Article;
import at.mci.newsmap.importer.data.entity.Topic;
import at.mci.newsmap.importer.data.service.ArticleService;
import at.mci.newsmap.importer.data.service.TopicService;
import at.mci.newsmap.importer.service.HttpService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleGraph;
import org.jgrapht.alg.connectivity.ConnectivityInspector;

@Service
@Slf4j
public class GroupingJob {
    private ArticleService articleService;
    private TopicService topicService;

    @Autowired
    public GroupingJob(
        HttpService httpService,
        @Qualifier("mistralBaseUrl") String baseUrl,
        @Qualifier("mistralApiKey") String apiKey,
        @Qualifier("grouperAgentId") String agentId,
        @Qualifier("grouperAgentVersion") Integer agentVersion,
        ArticleService articleService,
        TopicService topicService,
        ObjectMapper objectMapper
    ) {
        this.articleService = articleService;
        this.topicService = topicService;
    }

    @Scheduled(fixedDelay = (1000 * 60 * 10), initialDelay = (1000 * 60 * 10))
    private void clusterNew() {
        List<Article> allArticles = new ArrayList<>(articleService.findAll());
        Collections.shuffle(allArticles);

        log.info("[ARTICLES FOUND] >> [{}]", allArticles.size());

        if (allArticles.isEmpty()) return;

        // We put each article in a support structure that enables easy comparison of average j-similarity
        List<ClusterSupportStructure> clusterSupportStructures = 
            createClusterSupportStructures(allArticles);

        // We group the similar ones into sets
        List<Set<Long>> clusterSets =
            clusterClusterSupportStructures(clusterSupportStructures, 0.5D);

        List<List<Long>> noSingles = new ArrayList<>();
        clusterSets.stream().forEach(l -> {
            if (l.size() > 1) noSingles.add(new ArrayList<Long>(l));
        });

        List<List<Long>> clusteredListsFinal = clusterSimilarLists(noSingles);

        List<Integer> positionsToDelete = new ArrayList<>();
        for (int i = 0; i < clusteredListsFinal.size(); i++) {
            List<Long> outer = clusteredListsFinal.get(i);
            for (int j = 0; j < clusteredListsFinal.size(); j++) {
                if (i != j) {
                    List<Long> inner = clusteredListsFinal.get(j);
                    if (outer.size() < inner.size() && inner.containsAll(outer)) {
                        positionsToDelete.add(i);
                        break;
                    }
                }
            }
        }
        Collections.sort(positionsToDelete, Collections.reverseOrder());
        for (int pos : positionsToDelete) {
            clusteredListsFinal.remove(pos);
        }

        setTopics(allArticles, clusteredListsFinal);
    }

    private List<ClusterSupportStructure> createClusterSupportStructures(List<Article> articles) {
        return articles.stream()
            .filter(a -> !a.getSummary().isBlank() && !a.getCategories().isEmpty() && !a.getHeadline().isBlank())
            .map(a -> new ClusterSupportStructure(a))
            .toList();
    }

    private List<Set<Long>> clusterClusterSupportStructures(
        List<ClusterSupportStructure> clusterSupportStructures, Double similarityThreshold
    ) {
        List<Set<Long>> clusterSets = new ArrayList<>();
        for (ClusterSupportStructure outer : clusterSupportStructures) {
            Set<Long> currentSet = new HashSet<>();
            currentSet.add(outer.getArticle().getId());
            clusterSets.add(currentSet);
            for (ClusterSupportStructure inner : clusterSupportStructures) {
                if (Double.compare(outer.getAverageJaccardSimilarity(inner), similarityThreshold) > 0) {
                    currentSet.add(inner.getArticle().getId());
                }
            }
        }
        return clusterSets;
    }

    private void setTopics(List<Article> articles, List<List<Long>> numberClusters) {
        Map<Long, Article> articleMap = new HashMap<>();
        articles.stream().forEach(article -> articleMap.putIfAbsent(article.getId(), article));
        
        List<List<Article>> articleClusters = new ArrayList<>();
        for (List<Long> numberCluster : numberClusters) {
            List<Article> articleCluster = new ArrayList<>();
            numberCluster.stream().forEach(id -> articleCluster.add(articleMap.get(id)));
            articleClusters.add(articleCluster);
        }

        for (List<Article> articleCluster : articleClusters) {
            Set<Topic> topicsInCluster = new HashSet<>();
            articleCluster.stream().forEach(article -> topicsInCluster.addAll(article.getTopics()));
            if (!topicsInCluster.isEmpty()) {
                for (Article article : articleCluster) {
                    List<Long> hasTopicIds = article.getTopics().stream().map(t -> t.getId()).toList();
                    for (Topic topic : topicsInCluster) {
                        if (!hasTopicIds.contains(topic.getId())) {
                            article.addTopic(topic);
                        }
                    }
                    articleService.update(article);
                }
            } else {
                Topic topic = new Topic();
				String topicName = articleCluster.getFirst().getHeadline();
				topic.setName(topicName);
                topic = topicService.saveOrGetExisting(topic);
                for (Article article : articleCluster) {
                    article.addTopic(topic);
                    articleService.update(article);
                }
            }
        }
    }

    @Data
    private class ClusterSupportStructure {
        private final Article article;
        private final Set<String> summaryBigrams;
        private final Set<String> categoryWords;
        private final Set<String> headlineWords;
        private final Set<String> tagsWords;

        public ClusterSupportStructure(Article article) {
            this.article = article;
            this.categoryWords = new HashSet<>(article.getCategories()
                .stream()
                .map(c -> c.getName().toLowerCase())
                .collect(Collectors.toSet())
            );
            this.tagsWords = new HashSet<>(article.getTags()
                .stream()
                .map(t -> t.getName().toLowerCase())
                .collect(Collectors.toSet())
            );
            this.headlineWords = new HashSet<>(Arrays.asList(
                article.getHeadline()
                .toLowerCase()
                .replaceAll("[^a-zA-Z0-9 ]", "")
                .split(" ")
            ));
            String[] summaryWordsRaw = article.getSummary()
                .toLowerCase()
                .replaceAll("[^a-zA-Z0-9 ]", "")
                .split(" ");
            this.summaryBigrams = new HashSet<>();
            if (summaryWordsRaw.length > 1) {
                for (int i = 0; i < summaryWordsRaw.length - 1; i++) {
                    String bigram = summaryWordsRaw[i].concat(" ").concat(summaryWordsRaw[i + 1]);
                    this.summaryBigrams.add(bigram);
                }
            }
        }

        public double getAverageJaccardSimilarity(ClusterSupportStructure css) {
            return (
                jaccardSimilarity(this.summaryBigrams, css.summaryBigrams) +
                jaccardSimilarity(this.headlineWords, css.headlineWords) +
                jaccardSimilarity(this.categoryWords, css.categoryWords) +
                jaccardSimilarity(this.tagsWords, css.tagsWords)
            ) / 4.0D;
        }
    }

    private static <T> double jaccardSimilarity(Set<T> set1, Set<T> set2) {
        Set<T> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        Set<T> union = new HashSet<>(set1);
        union.addAll(set2);
        if (union.isEmpty()) return 0.0;
        return (double) intersection.size() / union.size();
    }

    public static List<List<Long>> clusterSimilarLists(List<List<Long>> input) {
        List<Set<Long>> sets = input.stream()
            .map(HashSet::new)
            .collect(Collectors.toList());
        Graph<Integer, DefaultEdge> graph = new SimpleGraph<>(DefaultEdge.class);
        for (int i = 0; i < sets.size(); i++) {
            graph.addVertex(i);
        }
        for (int i = 0; i < sets.size(); i++) {
            for (int j = i + 1; j < sets.size(); j++) {
                double similarity = jaccardSimilarity(sets.get(i), sets.get(j));
                if (similarity > 0.3) {
                    graph.addEdge(i, j);
                }
            }
        }
        List<Set<Integer>> connectedComponents = new ConnectivityInspector<>(graph).connectedSets();
        List<List<Long>> clusteredLists = new ArrayList<>();
        for (Set<Integer> component : connectedComponents) {
            Set<Long> mergedSet = new HashSet<>();
            for (int node : component) {
                mergedSet.addAll(sets.get(node));
            }
            clusteredLists.add(new ArrayList<>(mergedSet));
        }
        return clusteredLists;
    }
}

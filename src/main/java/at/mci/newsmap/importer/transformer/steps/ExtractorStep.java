package at.mci.newsmap.importer.transformer.steps;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import at.mci.newsmap.importer.ArticleWrapper;
import at.mci.newsmap.importer.data.entity.Article;
import at.mci.newsmap.importer.data.entity.ArticleType;
import at.mci.newsmap.importer.data.entity.Author;
import at.mci.newsmap.importer.data.entity.Category;
import at.mci.newsmap.importer.data.entity.Language;
import at.mci.newsmap.importer.data.entity.Source;
import at.mci.newsmap.importer.data.entity.Tag;
import at.mci.newsmap.importer.data.entity.location.City;
import at.mci.newsmap.importer.data.entity.location.Country;
import at.mci.newsmap.importer.data.entity.location.Location;
import at.mci.newsmap.importer.data.entity.location.Region;
import at.mci.newsmap.importer.service.HttpService;
import at.mci.newsmap.importer.service.LLM.Request;
import at.mci.newsmap.importer.transformer.Transforms;

@Slf4j
@NoArgsConstructor
@Component
public class ExtractorStep implements Transforms<ArticleWrapper> {
    private HttpService httpService;
    private String baseUrl;
    private String apiKey;
    private String agentId;
    private Integer agentVersion;
    private ObjectMapper objectMapper;

    @Autowired
    public ExtractorStep(
        HttpService httpService,
        @Qualifier("mistralBaseUrl") String baseUrl,
        @Qualifier("mistralApiKey") String apiKey,
        @Qualifier("extractorAgentId") String agentId,
        @Qualifier("extractorAgentVersion") Integer agentVersion,
        ObjectMapper objectMapper
    ) {
        this.httpService = httpService;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.agentId = agentId;
        this.agentVersion = agentVersion;
        this.objectMapper = objectMapper;
    }

    @Override
    public CompletableFuture<ArticleWrapper> transform(ArticleWrapper item) {

        Request agentRequest = new Request(agentId, agentVersion, item.getImportedData());
        String requestJsonString = null;
        try {
            requestJsonString = objectMapper.writeValueAsString(agentRequest);
        } catch (JsonProcessingException e) {
            // Can be left unhandled
        }

        RequestBody body = RequestBody.create(
            requestJsonString,
            MediaType.get("application/json; charset=utf-8")
        );

        okhttp3.Request request = new okhttp3.Request.Builder()
            .url(baseUrl)
            .post(body)
            .addHeader("Content-Type", "application/json")
            .addHeader("Authorization", "Bearer " + apiKey)
            .build();

        String responseString = null;
        try (Response response = httpService.execute(request)) {
            if (!response.isSuccessful()) {
                log.error(
                    "[{}] >> FAILED >> request to extraction service failed, setting burn-flag. Description: {}",
                    item.getId().toString(),
                    response.code()
                );
                item.setBurn(true);
                return CompletableFuture.completedFuture(item);
            }

            try (ResponseBody responseBody = response.body()) {
                if (responseBody == null) {
                    log.error(
                        "[{}] >> FAILED >> response body was empty, setting burn-flag.",
                        item.getId().toString()
                    );
                    item.setBurn(true);
                    return CompletableFuture.completedFuture(item);
                }
                responseString = responseBody.string();
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Ran into error while executing request. Message: " + e.getMessage());
        }
        
        String content = new JSONObject(responseString)
            .getJSONArray("outputs")
            .getJSONObject(0)
            .getString("content");
            
        try {
            addToArticle(content, item);
        } catch (RuntimeException e) {
            log.error(
                "[{}] >> FAILED >> failed to extract fields, setting burn-flag. Description: {}",
                item.getId().toString(),
                e.getMessage()
            );
            item.setBurn(true);
        }
        return CompletableFuture.completedFuture(item); 
    }

    private void addToArticle(String articleJsonString, ArticleWrapper articleWrapper) {
        Article article = articleWrapper.getArticle();
        JsonNode jsonNode = null;
        try {
            jsonNode = objectMapper.readValue(articleJsonString, JsonNode.class);
        } catch(JsonProcessingException e) {
            throw new RuntimeException("articleJsonString failed to parse to JsonNode");
        }

        List<String> logErrorFields = new ArrayList<>();
        Boolean hasPassedFlag = true;

        ArticleType articleType =
            jsonNode.has("articleType") && !jsonNode.get("articleType").isNull()
                ? new ArticleType(jsonNode.get("articleType").asText())
                : null;

        Instant publishedAt = null;
        try {
            publishedAt = 
                jsonNode.has("publishingDate") && !jsonNode.get("publishingDate").isNull()
                    ? Instant.parse(jsonNode.get("publishingDate").asText())
                    : null;
        } catch(DateTimeParseException e) {
            // publishedAtToAdd can be null
        }
        
        Language language =
            jsonNode.has("languageCode") && !jsonNode.get("languageCode").isNull()
                ? new Language(jsonNode.get("languageCode").asText())
                : null;
        
        String headline =
            jsonNode.has("headline") && !jsonNode.get("headline").isNull()
                ? jsonNode.get("headline").asText()
                : null;

        String summary =
            jsonNode.has("summary") && !jsonNode.get("summary").isNull()
                ? jsonNode.get("summary").asText()
                : null;

        String articleDomain = null;
        try {
            articleDomain = extractDomain(article.getUrl());
        } catch (MalformedURLException | URISyntaxException e) {
            logErrorFields.add(
                "articleDomain (" + e.getMessage().substring(0, Math.min(50, e.getMessage().length())) + ")"
            );
        }

        String sourceName =
            jsonNode.has("sourceName") && !jsonNode.get("sourceName").isNull()
                ? jsonNode.get("sourceName").asText()
                : null;
        if (sourceName == null) {
            logErrorFields.add("sourceName");
            hasPassedFlag = false;
        }

        Source sourceToAdd = new Source(sourceName, articleDomain);

        List<Category> categories = new ArrayList<>();
        JsonNode categoriesArray = jsonNode.get("category");
        if (categoriesArray != null && categoriesArray.isArray() && categoriesArray.size() > 0) {
            for (int i = 0; i < categoriesArray.size(); i++) {
                categories.add(new Category(categoriesArray.get(i).asText()));
            }
        }
        if (categories.isEmpty()) {
            logErrorFields.add("categories (empty)");
            hasPassedFlag = false;
        }
        
        List<Tag> tags = new ArrayList<>();
        JsonNode tagsArray = jsonNode.get("tags");
        if (tagsArray != null && tagsArray.isArray() && tagsArray.size() > 0) {
            for (int i = 0; i < tagsArray.size(); i++) {
                tags.add(new Tag(tagsArray.get(i).asText()));
            }
        }
        if (tags.isEmpty()) {
            logErrorFields.add("tags (empty)");
            hasPassedFlag = false;
        }

        List<Author> authors = new ArrayList<>();
        JsonNode authorsArray = jsonNode.get("authors");
        if (authorsArray != null && authorsArray.isArray() && authorsArray.size() > 0) {
            for (int i = 0; i < authorsArray.size(); i++) {
                JsonNode author = authorsArray.get(i);
                
                String fullName =
                    author.has("fullName") && !author.get("fullName").isNull()
                        ? fullName = author.get("fullName").asText()
                        : null;
                if (fullName == null) {
                    log.error(
                        "[{}] >> WARN >> failed to extract fullName of authors entry {} out of {}. Continue with next author. Raw entry: '{}'",
                        articleWrapper.getId().toString(),
                        i,
                        authorsArray.size(),
                        author.toString()
                    );
                    continue;
                }

                String firstName =
                    author.has("firstName") && !author.get("firstName").isNull()
                        ? author.get("firstName").asText()
                        : null;

                String lastName =
                    author.has("lastName") && !author.get("lastName").isNull()
                        ? author.get("lastName").asText()
                        : null;

                authors.add(new Author(fullName, firstName, lastName));
            }
        }

        if (authors.isEmpty()) {
            logErrorFields.add("authors (empty)");
            hasPassedFlag = false;
        }

        List<Location> locations = new ArrayList<>();
        JsonNode locationsArray = jsonNode.get("locations");
        if (locationsArray != null && locationsArray.isArray() && locationsArray.size() > 0) {
            for (int i = 0; i < locationsArray.size(); i++) {
                JsonNode location = locationsArray.get(i);

                String locationName = null;
                if (location.has("location") && !location.get("location").isNull()) {
                    locationName = location.get("location").asText();
                } else {
                    log.error(
                        "[{}] >> WARN >> failed to extract locationName of locations entry {} out of {}. Continue with next location. Raw entry: '{}'",
                        articleWrapper.getId().toString(),
                        i,
                        locationsArray.size(),
                        location.toString()
                    );
                    continue;
                }

                String locationType = null;
                if (location.has("locationType") && !location.get("locationType").isNull()) {
                    locationType = location.get("locationType").asText();
                } else {
                    log.error(
                        "[{}] >> WARN >> failed to extract locationType of locations entry {} out of {}. Continue with next location. Raw entry: '{}'",
                        articleWrapper.getId().toString(),
                        i,
                        locationsArray.size(),
                        location.toString()
                    );
                    continue;
                }

                Location tempLocation = switch(locationType) {
                        case "city" -> new City(locationName);
                        case "region" -> new Region(locationName);
                        case "country" -> new Country(locationName);
                        default -> null;
                    };

                locations.add(tempLocation);
            }
        }

        if (locations.isEmpty()) {
            logErrorFields.add("locations (empty)");
            hasPassedFlag = false;
        }

        if (!hasPassedFlag) {
            log.error(
                "[{}] >> FAILED >> failed to extract [{}/11] fields ({}) from '{}'",
                articleWrapper.getId().toString(),
                logErrorFields.size(),
                String.join(",", logErrorFields),
                articleJsonString
            );
            throw new RuntimeException("Show stoppers in articleJsonString.");
        };

        article.setArticleType(articleType);
        article.setPublishedAt(publishedAt);
        article.setLanguage(language);
        article.setHeadline(headline);
        article.setSummary(summary);
        article.setSource(sourceToAdd);
        article.setCategories(categories);
        article.setTags(tags);
        article.setAuthors(authors);
        article.setLocations(locations);
        article.setImportedAt(Instant.now());

        log.info("[{}] >> PASSED >> article updated.", articleWrapper.getId().toString());
    }

    public static String extractDomain(String urlString) throws MalformedURLException, URISyntaxException {
        String host = new URI(urlString).toURL().getHost();
        int portIndex = host.indexOf(':');
        if (portIndex != -1) {
            host = host.substring(0, portIndex);
        }
        return host;
    }
}

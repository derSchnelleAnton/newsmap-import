package at.mci.newsmap.importer.importer;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import at.mci.newsmap.importer.ArticleWrapper;
import at.mci.newsmap.importer.data.entity.Article;
import at.mci.newsmap.importer.service.DuplicateCheckerService;
import at.mci.newsmap.importer.service.HttpService;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

@Service
@Slf4j
public class NewsAPIStrategy implements RunsOn<CompletesWith<ArticleWrapper>> {
    private HttpService httpService;
    private String baseUrl;
    private String newsApiKey;
    private Long expirationHoursUrl;
    private DuplicateCheckerService duplicateChecker;
    @Setter private String query;

    @Autowired
    public NewsAPIStrategy(
        HttpService httpService,
        @Qualifier("newsApiBaseUrl") String baseUrl,
        @Qualifier("newsApiKey") String newsApiKey,
        @Qualifier("expirationHoursUrl") Long expirationHoursUrl,
        DuplicateCheckerService duplicateChecker
    ) {
        this.httpService = httpService;
        this.baseUrl = baseUrl;
        this.newsApiKey = newsApiKey;
        this.expirationHoursUrl = expirationHoursUrl;
        this.duplicateChecker = duplicateChecker;
    }

    private String doQuery() throws RuntimeException {
        String url = new StringBuilder()
            .append(baseUrl)
            .append("/")
            .append(query)
            .append("&apiKey=")
            .append(newsApiKey)
            .toString();

        Request request = new Request.Builder()
            .url(url)
            .get()
            .build();

        try (Response response = httpService.execute(request)) {
            if (!response.isSuccessful()) {
                throw new RuntimeException(String.valueOf(response.code()));
            }
            
            try (ResponseBody responseBody = response.body()) {
                if (responseBody == null) {
                    throw new RuntimeException("empty response body");
                }
                return responseBody.string();
            }
            
        } catch (IOException e) {
            throw new RuntimeException("IOException: " + e.getMessage());
        }
    }

    private String fetchHtml(String url) {
        Request request = new Request.Builder()
            .url(url)
            .get()
            .build();

        try (Response response = httpService.execute(request)) {
            if (!response.isSuccessful()) {
                throw new RuntimeException(String.valueOf(response.code()));
            }

            try (ResponseBody responseBody = response.body()) {
                if (responseBody == null) {
                    throw new RuntimeException("empty response body");
                }
                return responseBody.string();
            }

        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void run(CompletesWith<ArticleWrapper> importerCallback) {
        String responseString = null;
        try {
            log.info("[NEW QUERY]: '{}'", query);
            responseString = doQuery();
        } catch (RuntimeException e) {
            log.error(
                "Failed to query News API.\n\tquery: '{}'\n\tHttpStatusCode: '{}'",
                query, e
            );
            return;
        }

        JSONObject response = new JSONObject(responseString);
        if (!response.has("articles") || response.getJSONArray("articles").isEmpty()) {
            log.error("News API response for query '{}' has no articles.", query);
            return;
        }

        JSONArray articles = response.getJSONArray("articles");
        for (int i = 0; i < articles.length(); i++) {
            JSONObject article = articles.getJSONObject(i);

            if (!article.has("url")) {
                log.error("[{}/{}] >> FAILED CHECK [1/5] >> no URL --> continue", i + 1, articles.length());
                continue;
            }
            String articleUrl = article.getString("url");

            if (articleUrl.isBlank()) {
                log.error("[{}/{}] >> FAILED CHECK [2/5] >> blank URL --> continue", i + 1, articles.length());
                continue;
            }

            if (duplicateChecker.hasBeenProcessedStrict(articleUrl)) {
                log.error("[{}/{}] >> FAILED CHECK [3/5] >> URL fetched before --> continue", i + 1, articles.length());
                continue;
            } else {
                Instant expiresAt = Instant.now().plus(expirationHoursUrl, ChronoUnit.HOURS);
                duplicateChecker.setEntry(articleUrl, expiresAt);
            }

            String articleBody = null;
            try {
                articleBody = fetchHtml(articleUrl);
            } catch (RuntimeException e) {
                log.error("[{}/{}] >> FAILED CHECK [4/5] >> failed to fetch HTML ({}) --> continue", i + 1, articles.length(), e.getMessage());
                continue;
            }

            if (articleBody == null || articleBody.isBlank()) {
                log.error("[{}/{}] >> FAILED CHECK [5/5] >> fetched empty HTML --> continue", i + 1, articles.length());
                continue;
            }

            Article newArticle = Article.builder().url(articleUrl).build();
            ArticleWrapper newArticleWrapper = ArticleWrapper.builder()
                .importedData(articleBody)
                .article(newArticle)
                .build();
            importerCallback.onComplete(newArticleWrapper);
            log.info(
                "[{}/{}] >> PASSED AS NEW [{}] >> created article wrapper for '{}'",
                i + 1, articles.length(),
                newArticleWrapper.getId().toString(),
                articleUrl
            );
        }
    }
}
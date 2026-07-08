package at.mci.newsmap.importer.importer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import at.mci.newsmap.importer.ArticleWrapper;
import at.mci.newsmap.importer.data.entity.Article;
import at.mci.newsmap.importer.service.DuplicateCheckerService;

@RestController
@RequestMapping("/api/importer")
public class ImporterController {
    private Importer importer;
    private DuplicateCheckerService duplicateCheckerService;

    @Autowired
    public ImporterController(
      Importer importer, DuplicateCheckerService duplicateCheckerService
    ) {
        this.importer = importer;
        this.duplicateCheckerService = duplicateCheckerService;
    }

    @PostMapping("/newsapi/query")
    public ResponseEntity<String> runQuery(@RequestParam(required = true) String query) {
        importer.importNewsAPI(query);
        return ResponseEntity.ok("Query processed: ".concat(query));
    }

    @PostMapping(value = "/newsapi/article", consumes = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> addToQueue(
        @RequestBody String html, @RequestParam(required = true) String url
    ) {
        if (duplicateCheckerService.hasBeenProcessedStrict(url)) {
          return ResponseEntity.badRequest().body("URL already in database.");
        }
        Article article = Article.builder().url(url).build();
        ArticleWrapper wrapper = ArticleWrapper.builder()
            .importedData(html)
            .article(article)
            .build();
        importer.onComplete(wrapper);
        return ResponseEntity.ok("Article processed: ".concat(url));
    }

}

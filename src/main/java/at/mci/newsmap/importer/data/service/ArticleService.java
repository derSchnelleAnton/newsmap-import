package at.mci.newsmap.importer.data.service;

import java.time.Instant;
import java.util.List;

import org.locationtech.jts.geom.Point;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import at.mci.newsmap.importer.data.entity.Article;
import at.mci.newsmap.importer.data.entity.ArticleType;
import at.mci.newsmap.importer.data.entity.Author;
import at.mci.newsmap.importer.data.entity.Category;
import at.mci.newsmap.importer.data.entity.Language;
import at.mci.newsmap.importer.data.entity.Source;
import at.mci.newsmap.importer.data.entity.Tag;
import at.mci.newsmap.importer.data.entity.location.Location;
import at.mci.newsmap.importer.data.repository.ArticleRepository;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Service
@Validated
@Slf4j
public class ArticleService {
    private ArticleRepository articleRepository;
    private AuthorService authorService;
    private CategoryService categoryService;
    private ArticleTypeService articleTypeService;
    private LanguageService languageService;
    private TagService tagService;
    private SourceService sourceService;
    private LocationService locationService;

    @Autowired
    public ArticleService(
        ArticleRepository articleRepository,
        AuthorService authorService,
        CategoryService categoryService,
        ArticleTypeService articleTypeService,
        LanguageService languageService,
        TagService tagService,
        SourceService sourceService,
        LocationService locationService
    ) {
        this.articleRepository = articleRepository;
        this.authorService = authorService;
        this.categoryService = categoryService;
        this.articleTypeService = articleTypeService;
        this.languageService = languageService;
        this.tagService = tagService;
        this.sourceService = sourceService;
        this.locationService = locationService;
    }

    @Transactional(rollbackOn = Exception.class)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public Article save(@Valid Article article) {

        Article existing = articleRepository.findByUrl(article.getUrl());
        if (existing != null) {
            throw new RuntimeException("Article already saved at " + existing.getCreatedAt().toString());
        }

        List<Author> savedAuthors = authorService.saveAllOrGetExisting(article.getAuthors());
        article.setAuthors(savedAuthors);

        List<Category> savedCategories = categoryService.saveAllOrGetExisting(article.getCategories());
        article.setCategories(savedCategories);

        ArticleType savedArticleType = articleTypeService.saveOrGetExisting(article.getArticleType());
        article.setArticleType(savedArticleType);

        Language savedLanguage = languageService.getCompleteOrGetOther(article.getLanguage());
        article.setLanguage(savedLanguage);

        List<Tag> savedTags = tagService.saveAllOrGetExisting(article.getTags());
        article.setTags(savedTags);

        Source savedSource = sourceService.saveOrGetExisting(article.getSource());
        article.setSource(savedSource);



        List <Location> locationsWithCoordinates = article.getLocations().stream().filter(location -> {
            Point point = (Point) location.getGeometry();
            return point != null && point.getY() != 0.0 && point.getX() != 0.0;
        }).toList();



        if (locationsWithCoordinates.isEmpty()) {
            throw new RuntimeException("Article has no geocoded locations.");
        }
        List<Location> savedLocations = locationsWithCoordinates.stream().map(location -> locationService.saveOrGetExisting(location)).toList();
        article.setLocations(savedLocations);

        
        try {
            return articleRepository.save(article);
        } catch (IllegalArgumentException e) {
            throw e;
        }
    }

    @Transactional
    public List<Article> findAll() {
      Instant cutOffDate = Instant.parse("2026-05-07T00:00:00Z");
        return articleRepository.findAll().stream().filter(article -> 
          article.getCreatedAt() != null
          && cutOffDate.isBefore(article.getCreatedAt())
        ).toList();
    }

    @Transactional
    public List<Article> findArticlesWithoutTopics() {
        Instant cutOffDate = Instant.parse("2026-05-07T00:00:00Z");
        return articleRepository.findAll().stream().filter(article -> 
          article.getTopics().isEmpty()
          && article.getCreatedAt() != null
          && cutOffDate.isBefore(article.getCreatedAt())
        ).toList();
    }

    @Transactional(rollbackOn = Exception.class)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public Article update(@Valid Article article) {
        return articleRepository.save(article);
    }

}

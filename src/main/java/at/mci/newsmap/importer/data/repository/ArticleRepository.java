package at.mci.newsmap.importer.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import at.mci.newsmap.importer.data.entity.Article;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    Article findByUrl(String url);

}

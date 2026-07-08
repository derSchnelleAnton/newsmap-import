package at.mci.newsmap.importer.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import at.mci.newsmap.importer.data.entity.ArticleType;

@Repository
public interface ArticleTypeRepository extends JpaRepository<ArticleType, Long> {

    ArticleType findByName(String name);

}

package at.mci.newsmap.importer.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import at.mci.newsmap.importer.data.entity.Source;

@Repository
public interface SourceRepository extends JpaRepository<Source, Long> {

    Source findByName(String name);

    Source findByUrl(String url);

}

package at.mci.newsmap.importer.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import at.mci.newsmap.importer.data.entity.Language;

@Repository
public interface LanguageRepository extends JpaRepository<Language, Long> {

    Language findByCode(String code);

    Language findByNameEnglish(String nameEnglish);

    Language findByNameNative(String nameNative);

}
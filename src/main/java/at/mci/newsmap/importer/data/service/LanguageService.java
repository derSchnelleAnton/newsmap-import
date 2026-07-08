package at.mci.newsmap.importer.data.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import at.mci.newsmap.importer.data.entity.Language;
import at.mci.newsmap.importer.data.repository.LanguageRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
@Validated
public class LanguageService {

    private LanguageRepository languageRepository;

    @Autowired
    public LanguageService(LanguageRepository languageRepository) {
        this.languageRepository = languageRepository;
    }

    @Transactional
    public Language save(@Valid Language language) {
        return languageRepository.save(language);
    }

    @Transactional
    public Language getCompleteOrGetOther(Language language) {
        Language l = languageRepository.findByCode(language.getCode());
        if (l != null) {
            return l;
        }
        return languageRepository.findByCode("xz"); // Gets language 'other'
    }

}

package at.mci.newsmap.importer.data.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import at.mci.newsmap.importer.data.entity.Source;
import at.mci.newsmap.importer.data.repository.SourceRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
@Validated
public class SourceService {

    private SourceRepository sourceRepository;

    @Autowired
    public SourceService(SourceRepository sourceRepository) {
        this.sourceRepository = sourceRepository;
    }

    @Transactional
    public Source saveOrGetExisting(@Valid Source source) {
        Source existing = sourceRepository.findByUrl(source.getUrl());
        if (existing == null) {
            return sourceRepository.save(source);
        }
        return existing;
    }
}
package at.mci.newsmap.importer.data.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import at.mci.newsmap.importer.data.entity.ArticleType;
import at.mci.newsmap.importer.data.repository.ArticleTypeRepository;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
@Validated
public class ArticleTypeService {

    private ArticleTypeRepository articleTypeRepository;

    @Autowired
    public ArticleTypeService(
        ArticleTypeRepository articleTypeRepository
    ) {
        this.articleTypeRepository = articleTypeRepository;
    }

    @Transactional(rollbackOn = Exception.class)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public ArticleType saveOrGetExisting(@Valid ArticleType articleType) {
        ArticleType existing = articleTypeRepository.findByName(articleType.getName());
        if (existing == null) {
            return articleTypeRepository.save(articleType);
        }
        return existing;
    }

}

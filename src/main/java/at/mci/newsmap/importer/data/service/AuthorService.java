package at.mci.newsmap.importer.data.service;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import at.mci.newsmap.importer.data.entity.Author;
import at.mci.newsmap.importer.data.repository.AuthorRepository;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
@Validated
public class AuthorService {
    private static final double SIMILARITY_THRESHOLD = 0.85D;

    private final AuthorRepository authorRepository;
    private final JaroWinklerSimilarity jaroWinklerSimilarity;

    @Autowired
    public AuthorService(
        AuthorRepository authorRepository,
        JaroWinklerSimilarity jaroWinklerSimilarity
    ) {
        this.authorRepository = authorRepository;
        this.jaroWinklerSimilarity = jaroWinklerSimilarity;
    }

    @Transactional(rollbackOn = Exception.class)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public Author saveOrGetExisting(@Valid Author author) {
        Double highestSimilarity = 0.0D;
        Author authorWithHighestSimilarity = null;

        for (Author a : authorRepository.findAll()) {
            Double currentSimilarity = jaroWinklerSimilarity.apply(author.getFullName(), a.getFullName());
            if (
                Double.compare(currentSimilarity, highestSimilarity) > 0
                && Double.compare(currentSimilarity, SIMILARITY_THRESHOLD) > 0
            ) {
                highestSimilarity = currentSimilarity;
                authorWithHighestSimilarity = a;
            }
        }

        if (authorWithHighestSimilarity != null) {
            return authorWithHighestSimilarity;
        }
        return authorRepository.save(author);
    }

    @Transactional(rollbackOn = Exception.class)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public List<Author> saveAllOrGetExisting(List<Author> authors) {
        List<Author> list = new ArrayList<>();
        for (Author author : authors) {
            list.add(saveOrGetExisting(author));
        }
        return list;
    }
}
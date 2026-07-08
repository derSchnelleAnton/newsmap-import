package at.mci.newsmap.importer.data.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import at.mci.newsmap.importer.data.entity.Tag;
import at.mci.newsmap.importer.data.repository.TagRepository;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
@Validated
public class TagService {

    private TagRepository tagRepository;

    @Autowired
    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Transactional(rollbackOn = Exception.class)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public Tag saveOrGetExisting(@Valid Tag tag) {
        Tag existing = tagRepository.findByName(tag.getName());
        if (existing == null) {
            return tagRepository.save(tag);
        }
        return existing;
    }

    @Transactional(rollbackOn = Exception.class)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public List<Tag> saveAllOrGetExisting(List<Tag> tags) {
        List<Tag> list = new ArrayList<>();
        for (Tag tag : tags) {
            list.add(saveOrGetExisting(tag));
        }
        return list;
    }
}
package at.mci.newsmap.importer.data.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import at.mci.newsmap.importer.data.entity.Category;
import at.mci.newsmap.importer.data.repository.CategoryRepository;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
@Validated
public class CategoryService {

    private CategoryRepository categoryRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(rollbackOn = Exception.class)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public Category saveOrGetExisting(@Valid Category category) {
        Category existing = categoryRepository.findByName(category.getName());
        if (existing == null) {
            return categoryRepository.save(category);
        }
        return existing;
    }

    @Transactional(rollbackOn = Exception.class)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    public List<Category> saveAllOrGetExisting(List<Category> categories) {
        List<Category> list = new ArrayList<>();
        for (Category category : categories) {
            list.add(saveOrGetExisting(category));
        }
        return list;
    }
}
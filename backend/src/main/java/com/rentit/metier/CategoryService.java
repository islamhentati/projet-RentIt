package com.rentit.metier;

import com.rentit.modele.dto.CategoryDtos.CategoryRequest;
import com.rentit.modele.entity.Category;
import com.rentit.exception.ConflictException;
import com.rentit.exception.ResourceNotFoundException;
import com.rentit.modele.repository.CategoryRepository;
import com.rentit.modele.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    public CategoryService(CategoryRepository categoryRepository, ItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable : " + id));
    }

    @Transactional
    public Category create(CategoryRequest req) {
        if (categoryRepository.findByNameIgnoreCase(req.name().trim()).isPresent()) {
            throw new ConflictException("Une catégorie porte déjà le nom : " + req.name());
        }
        Category cat = new Category();
        cat.setName(req.name().trim());
        cat.setDescription(req.description());
        if (req.icon() != null && !req.icon().isBlank()) cat.setIcon(req.icon().trim());
        return categoryRepository.save(cat);
    }

    @Transactional
    public Category update(Long id, CategoryRequest req) {
        Category existing = findById(id);
        categoryRepository.findByNameIgnoreCase(req.name().trim())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ConflictException("Une autre catégorie porte déjà le nom : " + req.name());
                });
        existing.setName(req.name().trim());
        existing.setDescription(req.description());
        if (req.icon() != null && !req.icon().isBlank()) existing.setIcon(req.icon().trim());
        return categoryRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Category existing = findById(id);
        if (itemRepository.existsByCategoryId(id)) {
            throw new ConflictException("Suppression impossible : des objets utilisent encore la catégorie « "
                    + existing.getName() + " ».");
        }
        categoryRepository.delete(existing);
    }
}

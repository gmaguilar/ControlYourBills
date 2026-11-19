package org.openapitools.service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.openapitools.client.BillsClient;
import org.openapitools.client.BillsPage;
import org.openapitools.entity.Category;
import org.openapitools.exception.CategoryInUseException;
import org.openapitools.exception.CategoryNameAlreadyExistsException;
import org.openapitools.exception.CategoryNotFoundException;
import org.openapitools.exception.InvalidCategoryHierarchyException;
import org.openapitools.exception.InvalidDataException;
import org.openapitools.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Categorías privadas de cada usuario
 */
@Service
public class CategoryService {

    static final int MAX_NAME_LENGTH = 100;
    static final int MAX_DESCRIPTION_LENGTH = 255;

    private final CategoryRepository categories;
    private final BillsClient bills;
    private final Clock clock;

    public CategoryService(CategoryRepository categories, BillsClient bills, Clock clock) {
        this.categories = categories;
        this.bills = bills;
        this.clock = clock;
    }

    /**
     * Crea una categoría principal ({@code isMain} verdadero, sin padre) o una subcategoría
     * ({@code isMain} falso, con un padre propio, activo y principal).
     */
    @Transactional
    public Category create(UUID userId, String name, String description, Boolean isMain, UUID parentId) {
        String cleanName = requireName(name);
        String cleanDescription = cleanDescription(description);
        boolean main = isMain == null || isMain;
        if (main && parentId != null) {
            throw new InvalidCategoryHierarchyException("A main category cannot have a parent category.");
        }
        if (!main && parentId == null) {
            throw new InvalidCategoryHierarchyException("A subcategory requires categoryMainId.");
        }
        if (!main) {
            Category parent = categories.findByIdAndUserIdAndActiveTrue(parentId, userId)
                    .orElseThrow(() -> new CategoryNotFoundException("Main category not found."));
            if (!parent.isMain()) {
                throw new InvalidCategoryHierarchyException("The parent category must be a main category.");
            }
        }
        requireFreeName(userId, cleanName, null);
        return categories.insert(Category.create(UUID.randomUUID(), userId, cleanName, cleanDescription, parentId,
                clock.instant()));
    }

    @Transactional(readOnly = true)
    public List<Category> list(UUID userId) {
        return categories.findByUserIdAndActiveTrueOrderByNameAsc(userId);
    }

    @Transactional(readOnly = true)
    public Category get(UUID userId, UUID categoryId) {
        return categories.findByIdAndUserIdAndActiveTrue(categoryId, userId)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found."));
    }

    /** Solo cambian nombre y descripción; la jerarquía no se puede modificar. */
    @Transactional
    public Category update(UUID userId, UUID categoryId, String name, String description) {
        String cleanName = requireName(name);
        String cleanDescription = cleanDescription(description);
        Category category = get(userId, categoryId);
        requireFreeName(userId, cleanName, categoryId);
        return categories.update(category.rename(cleanName, cleanDescription));
    }

    /**
     * Borrado lógico.
     */
    @Transactional
    public Category deactivate(UUID userId, UUID categoryId) {
        Category category = get(userId, categoryId);
        if (categories.existsByParentIdAndActiveTrue(categoryId)) {
            throw new CategoryInUseException("The category has active subcategories.");
        }
        if (bills.hasActiveBills(categoryId)) {
            throw new CategoryInUseException("The category has active bills.");
        }
        return categories.update(category.deactivate());
    }

    /**
     * Gastos activos de una categoría propia, paginados.
     */
    public BillsPage listBills(UUID userId, UUID categoryId, int page, int size) {
        get(userId, categoryId);
        return bills.listBills(categoryId, page, size);
    }

    private void requireFreeName(UUID userId, String name, UUID excludedId) {
        String normalized = Category.normalize(name);
        boolean taken = excludedId == null
                ? categories.existsByUserIdAndNameNormalizedAndActiveTrue(userId, normalized)
                : categories.existsByUserIdAndNameNormalizedAndActiveTrueAndIdNot(userId, normalized, excludedId);
        if (taken) {
            throw new CategoryNameAlreadyExistsException("Category name already exists.");
        }
    }

    private static String requireName(String name) {
        String clean = name == null ? "" : name.strip();
        if (clean.isEmpty()) {
            throw new InvalidDataException("name must not be blank.");
        }
        if (clean.length() > MAX_NAME_LENGTH) {
            throw new InvalidDataException("name must have at most " + MAX_NAME_LENGTH + " characters.");
        }
        return clean;
    }

    private static String cleanDescription(String description) {
        String clean = description == null ? "" : description.strip();
        if (clean.length() > MAX_DESCRIPTION_LENGTH) {
            throw new InvalidDataException("description must have at most " + MAX_DESCRIPTION_LENGTH + " characters.");
        }
        return clean;
    }
}

package org.openapitools.repository;

import org.openapitools.entity.Category;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends CrudRepository<Category, UUID>, CategoryWriter {

    Optional<Category> findByIdAndUserIdAndActiveTrue(UUID id, UUID userId);

    List<Category> findByUserIdAndActiveTrueOrderByNameAsc(UUID userId);

    boolean existsByUserIdAndNameNormalizedAndActiveTrue(UUID userId, String nameNormalized);

    boolean existsByUserIdAndNameNormalizedAndActiveTrueAndIdNot(UUID userId, String nameNormalized, UUID id);

    boolean existsByParentIdAndActiveTrue(UUID parentId);

}

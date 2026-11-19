package org.openapitools.repository;

import org.openapitools.entity.Category;

public interface CategoryWriter {

    Category insert(Category category);
    Category update(Category category);
}

package org.openapitools.repository;

import org.openapitools.entity.Category;
import org.springframework.dao.DataAccessException;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.conversion.DbActionExecutionException;

public class CategoryWriterImpl implements CategoryWriter{
    private final JdbcAggregateTemplate template;

    public CategoryWriterImpl(JdbcAggregateTemplate template) {
        this.template = template;
    }

    @Override
    public Category insert(Category category) {
        try {
            return template.insert(category);
        } catch (DbActionExecutionException e) {
            throw unwrap(e);
        }
    }

    @Override
    public Category update(Category category) {
        try {
            return template.update(category);
        } catch (DbActionExecutionException e) {
            throw unwrap(e);
        }
    }

    /** Devuelve la causa (p. ej. DuplicateKeyException) para que GlobalExceptionHandler la traduzca a 409. */
    private static RuntimeException unwrap(DbActionExecutionException e) {
        return e.getCause() instanceof DataAccessException cause ? cause : e;
    }
}

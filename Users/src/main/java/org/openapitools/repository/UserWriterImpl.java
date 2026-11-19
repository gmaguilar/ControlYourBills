package org.openapitools.repository;

import org.openapitools.entity.User;
import org.springframework.dao.DataAccessException;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.conversion.DbActionExecutionException;

public class UserWriterImpl implements UserWriter {

    private final JdbcAggregateTemplate template;

    public UserWriterImpl(JdbcAggregateTemplate template) {
        this.template = template;
    }

    @Override
    public User insert(User user) {
        try {
            return template.insert(user);
        } catch (DbActionExecutionException e) {
            throw unwrap(e);
        }
    }

    @Override
    public User update(User user) {
        try {
            return template.update(user);
        } catch (DbActionExecutionException e) {
            throw unwrap(e);
        }
    }

    private static RuntimeException unwrap(DbActionExecutionException e) {
        return e.getCause() instanceof DataAccessException cause ? cause : e;
    }
}

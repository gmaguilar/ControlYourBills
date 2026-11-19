package org.openapitools.repository;

import org.openapitools.entity.Bill;
import org.springframework.dao.DataAccessException;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.conversion.DbActionExecutionException;

public class BillWriterImpl implements BillWriter {

    private final JdbcAggregateTemplate template;

    public BillWriterImpl(JdbcAggregateTemplate template) {
        this.template = template;
    }

    @Override
    public Bill insert(Bill bill) {
        try {
            return template.insert(bill);
        } catch (DbActionExecutionException e) {
            throw unwrap(e);
        }
    }

    @Override
    public Bill update(Bill bill) {
        try {
            return template.update(bill);
        } catch (DbActionExecutionException e) {
            throw unwrap(e);
        }
    }

    /** Devuelve la causa para que GlobalExceptionHandler la traduzca (409 en conflictos) y no un 500. */
    private static RuntimeException unwrap(DbActionExecutionException e) {
        return e.getCause() instanceof DataAccessException cause ? cause : e;
    }
}
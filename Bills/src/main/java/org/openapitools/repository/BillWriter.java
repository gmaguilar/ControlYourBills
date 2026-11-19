package org.openapitools.repository;

import org.openapitools.entity.Bill;

public interface BillWriter {

    Bill insert(Bill bill);
    Bill update(Bill bill);
}

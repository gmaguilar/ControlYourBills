package org.openapitools.repository;

import java.util.List;
import java.util.UUID;
import org.openapitools.entity.Bill;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

public interface BillRepository extends CrudRepository<Bill, UUID>, BillWriter {

    /** Gastos activos en los que el usuario es propietario o partícipe (base del cálculo de qtyWasted). */
    @Query("SELECT * FROM bill WHERE is_active = 1 AND (user_id = :userId OR partaker_id = :userId)")
    List<Bill> findActiveInvolving(@Param("userId") UUID userId);
}

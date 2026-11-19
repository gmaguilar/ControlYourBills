package org.openapitools.service;

import java.util.UUID;
import org.openapitools.client.UsersClient;
import org.openapitools.repository.BillRepository;
import org.springframework.stereotype.Service;

/**
 * Recalcular el qtyWasted de un usuario y se sincroniza con Users
 */

@Service
public class SpendingSyncService {
    private final BillRepository bills;
    private final SpendingCalculator calculator;
    private final UsersClient users;

    public SpendingSyncService(BillRepository bills, SpendingCalculator calculator, UsersClient users) {
        this.bills = bills;
        this.calculator = calculator;
        this.users = users;
    }

    public void synchronize(UUID userId) {
        users.replaceQtyWasted(userId, calculator.totalFor(userId, bills.findActiveInvolving(userId)));
    }
}

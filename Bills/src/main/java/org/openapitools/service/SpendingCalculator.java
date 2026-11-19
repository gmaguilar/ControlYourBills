package org.openapitools.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import org.openapitools.entity.Bill;
import org.springframework.stereotype.Component;

/**
 * Si el gasto no es compartido, el usuario asume el 100% del gasto.
 * Si el gasto es compartido, se divide 50% con el otro usuario. Los gastos se comparten solo entre dos usuarios.
 */

@Component
public class SpendingCalculator {
    public BigDecimal totalFor(UUID userId, List<Bill> bills) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Bill bill : bills) {
            if (!bill.isActive()) {
                continue;
            }
            if (bill.getUserId().equals(userId)) {
                // El total, comprueba si es compartida, si es así, divide, sino, el 100% del total es para el usuario
                total = total.add(bill.isShared() ? bill.getQuantity().subtract(partakerShare(bill)) : bill.getQuantity());
            } else if (userId.equals(bill.getPartakerId())) {
                total = total.add(partakerShare(bill));
            }
        }
        return total.setScale(2, RoundingMode.UNNECESSARY);
    }

    private static BigDecimal partakerShare(Bill bill) {
        return bill.getQuantity().divide(BigDecimal.valueOf(2), 2, RoundingMode.DOWN);
    }
}

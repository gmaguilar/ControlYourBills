package org.openapitools.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.UUID;
import org.openapitools.client.CategoryClient;
import org.openapitools.entity.Bill;
import org.openapitools.entity.BillFilter;
import org.openapitools.entity.PaymentMethod;
import org.openapitools.exception.BillAccessDeniedException;
import org.openapitools.exception.BillNotFoundException;
import org.openapitools.exception.InvalidDataException;
import org.openapitools.repository.BillRepository;
import org.openapitools.repository.BillSearchRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gastos del usuario autenticado.
 */
@Service
public class BillService {

    static final int MAX_DESCRIPTION_LENGTH = 255;

    private final BillRepository bills;
    private final BillSearchRepository search;
    private final CategoryClient categories;
    private final SpendingSyncService spending;
    private final AmountValidator amounts;
    private final Clock clock;

    public BillService(BillRepository bills, BillSearchRepository search, CategoryClient categories,
                       SpendingSyncService spending, AmountValidator amounts, Clock clock) {
        this.bills = bills;
        this.search = search;
        this.categories = categories;
        this.spending = spending;
        this.amounts = amounts;
        this.clock = clock;
    }

    /**
     * @param declaredUserId {@code userId} obsoleto de la petición: si viene, debe ser el del token (403)
     */
    @Transactional
    public Bill create(UUID requester, UUID declaredUserId, BigDecimal quantity, String description, UUID categoryId,
                       PaymentMethod paymentMethod) {
        requireSameUser(requester, declaredUserId);
        BigDecimal amount = amounts.requirePositive(quantity, "quantity");
        String cleanDescription = requireDescription(description);
        categories.ensureUsable(categoryId);
        Bill saved = bills.insert(Bill.create(UUID.randomUUID(), requester, amount, cleanDescription, categoryId,
                paymentMethod, clock.instant()));
        spending.synchronize(requester);
        return saved;
    }

    /** Un gasto propio, activo o eliminado. Inexistente   404; de otro usuario   403. */
    @Transactional(readOnly = true)
    public Bill get(UUID requester, UUID billId) {
        return findOwned(requester, billId);
    }

    /** Búsqueda paginada. El filtro ya lleva el propietario (el solicitante). */
    @Transactional(readOnly = true)
    public Page<Bill> list(BillFilter filter, UUID declaredUserId, Pageable pageable) {
        requireSameUser(filter.ownerId(), declaredUserId);
        if (filter.from() != null && filter.to() != null && filter.from().isAfter(filter.to())) {
            throw new InvalidDataException("initialDate must not be after finalDate.");
        }
        if (filter.minQuantity() != null && filter.maxQuantity() != null
                && filter.minQuantity().compareTo(filter.maxQuantity()) > 0) {
            throw new InvalidDataException("quantityMin must not be greater than quantityMax.");
        }
        return search.search(filter, pageable);
    }

    /** Solo un gasto activo propio. La categoría se valida únicamente si cambia. */
    @Transactional
    public Bill update(UUID requester, UUID billId, BigDecimal quantity, String description, UUID categoryId,
                       PaymentMethod paymentMethod) {
        Bill current = findOwnedActive(requester, billId);
        BigDecimal amount = amounts.requirePositive(quantity, "quantity");
        String cleanDescription = requireDescription(description);
        if (!current.getCategoryId().equals(categoryId)) {
            categories.ensureUsable(categoryId);
        }
        Bill saved = bills.update(current.update(amount, cleanDescription, categoryId, paymentMethod, clock.instant()));
        spending.synchronize(requester);
        return saved;
    }

    /** Borrado lógico de un gasto activo propio. */
    @Transactional
    public Bill delete(UUID requester, UUID billId) {
        Bill current = findOwnedActive(requester, billId);
        Bill saved = bills.update(current.delete(clock.instant()));
        spending.synchronize(requester);
        return saved;
    }

    private Bill findOwned(UUID requester, UUID billId) {
        Bill bill = bills.findById(billId).orElseThrow(() -> new BillNotFoundException("Bill not found."));
        if (!bill.isOwnedBy(requester)) {
            throw new BillAccessDeniedException("Forbidden.");
        }
        return bill;
    }

    private Bill findOwnedActive(UUID requester, UUID billId) {
        Bill bill = findOwned(requester, billId);
        if (!bill.isActive()) {
            throw new BillNotFoundException("Bill not found.");
        }
        return bill;
    }

    private static void requireSameUser(UUID requester, UUID declaredUserId) {
        if (declaredUserId != null && !declaredUserId.equals(requester)) {
            throw new BillAccessDeniedException("Forbidden.");
        }
    }

    private static String requireDescription(String description) {
        String clean = description == null ? "" : description.strip();
        if (clean.isEmpty()) {
            throw new InvalidDataException("description must not be blank.");
        }
        if (clean.length() > MAX_DESCRIPTION_LENGTH) {
            throw new InvalidDataException("description must have at most " + MAX_DESCRIPTION_LENGTH + " characters.");
        }
        return clean;
    }
}

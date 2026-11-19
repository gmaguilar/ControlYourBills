package org.openapitools.controller;

import java.math.BigDecimal;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.openapitools.api.BillApi;
import org.openapitools.entity.BillFilter;
import org.openapitools.mapper.BillMapper;
import org.openapitools.model.Bill;
import org.openapitools.model.BillRequest;
import org.openapitools.model.BillUpdateRequest;
import org.openapitools.model.PaymentMethod;
import org.openapitools.model.StatusBill;
import org.openapitools.security.AuthenticatedUser;
import org.openapitools.service.BillService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador de /bill. Solo convierte y delega
 */
@RestController
public class BillController implements BillApi {

    static final String TOTAL_COUNT = "X-Total-Count";

    private final BillService service;
    private final BillMapper mapper;
    private final AuthenticatedUser authenticatedUser;

    public BillController(BillService service, BillMapper mapper, AuthenticatedUser authenticatedUser) {
        this.service = service;
        this.mapper = mapper;
        this.authenticatedUser = authenticatedUser;
    }

    @Override
    public ResponseEntity<Bill> createBill(BillRequest request) {
        org.openapitools.entity.Bill created = service.create(authenticatedUser.id(), request.getUserId(),
                request.getQuantity(), request.getDescription(), request.getCategoryId(),
                mapper.toEntity(request.getPaymentMethod()));
        return ResponseEntity.created(URI.create("/bill/" + created.getId())).body(mapper.toResponse(created));
    }

    @Override
    public ResponseEntity<List<Bill>> listBill(UUID userId, UUID categoryId, StatusBill status,
                                               PaymentMethod paymentMethod, OffsetDateTime initialDate, OffsetDateTime finalDate, BigDecimal quantityMin,
                                               BigDecimal quantityMax, String text, UUID partakerId, Boolean isActive, Integer page, Integer size) {
        BillFilter filter = new BillFilter(authenticatedUser.id(), categoryId, mapper.toEntity(status),
                mapper.toEntity(paymentMethod), mapper.toInstant(initialDate), mapper.toInstant(finalDate),
                quantityMin, quantityMax, text, partakerId, isActive == null || isActive);
        Page<org.openapitools.entity.Bill> result = service.list(filter, userId, PageRequest.of(page, size));
        return ResponseEntity.ok()
                .header(TOTAL_COUNT, String.valueOf(result.getTotalElements()))
                .body(mapper.toResponses(result.getContent()));
    }

    @Override
    public ResponseEntity<Bill> getBillById(UUID billId) {
        return ResponseEntity.ok(mapper.toResponse(service.get(authenticatedUser.id(), billId)));
    }

    @Override
    public ResponseEntity<Bill> updateBill(UUID billId, BillUpdateRequest request) {
        return ResponseEntity.ok(mapper.toResponse(service.update(authenticatedUser.id(), billId,
                request.getQuantity(), request.getDescription(), request.getCategoryId(),
                mapper.toEntity(request.getPaymentMethod()))));
    }

    @Override
    public ResponseEntity<Bill> deleteBill(UUID billId) {
        return ResponseEntity.ok(mapper.toResponse(service.delete(authenticatedUser.id(), billId)));
    }
}

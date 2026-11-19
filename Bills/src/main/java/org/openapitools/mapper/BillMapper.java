package org.openapitools.mapper;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.openapitools.entity.BillStatus;
import org.openapitools.entity.PaymentMethod;
import org.openapitools.model.Bill;
import org.openapitools.model.PartakerBudget;
import org.springframework.stereotype.Component;

/** Conversión entre la entidad y los DTO generados*/
@Component
public class BillMapper {

    public Bill toResponse(org.openapitools.entity.Bill bill) {
        Bill dto = new Bill(
                bill.getId(),
                bill.getUserId(),
                bill.getQuantity(),
                bill.getDescription(),
                bill.getCategoryId(),
                org.openapitools.model.StatusBill.valueOf(bill.getStatus().name()),
                org.openapitools.model.PaymentMethod.valueOf(bill.getPaymentMethod().name()),
                bill.isShared(),
                utc(bill.getCreationDate()),
                utc(bill.getUpdateDate()),
                bill.isActive());
        dto.partaker(bill.isShared() ? new PartakerBudget(bill.getPartakerId()) : null);
        dto.deleteDate(utc(bill.getDeleteDate()));
        return dto;
    }

    public List<Bill> toResponses(List<org.openapitools.entity.Bill> bills) {
        return bills.stream().map(this::toResponse).toList();
    }

    public PaymentMethod toEntity(org.openapitools.model.PaymentMethod method) {
        return method == null ? null : PaymentMethod.valueOf(method.name());
    }

    public BillStatus toEntity(org.openapitools.model.StatusBill status) {
        return status == null ? null : BillStatus.valueOf(status.name());
    }

    public Instant toInstant(OffsetDateTime value) {
        return value == null ? null : value.toInstant();
    }

    private static OffsetDateTime utc(Instant instant) {
        return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
    }
}

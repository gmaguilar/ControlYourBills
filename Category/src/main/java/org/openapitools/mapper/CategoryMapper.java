package org.openapitools.mapper;

import java.time.ZoneOffset;
import java.util.List;
import org.openapitools.client.BillSummaryView;
import org.openapitools.model.BillSummary;
import org.openapitools.model.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toResponse(org.openapitools.entity.Category category) {
        return new Category(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getCreatedAt().atOffset(ZoneOffset.UTC),
                category.getUserId(),
                category.isActive(),
                category.isMain())
                .categoryMainId(category.getParentId()); // nulo explícito en las principales
    }

    public List<Category> toResponses(List<org.openapitools.entity.Category> categories) {
        return categories.stream().map(this::toResponse).toList();
    }

    public List<BillSummary> toBillSummaries(List<BillSummaryView> bills) {
        return bills.stream()
                .map(b -> new BillSummary(b.billId(), b.quantity(), b.description(),
                        b.creationDate().atOffset(ZoneOffset.UTC)))
                .toList();
    }
}

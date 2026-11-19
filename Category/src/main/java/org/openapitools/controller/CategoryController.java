package org.openapitools.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.openapitools.api.CategoryApi;
import org.openapitools.mapper.CategoryMapper;
import org.openapitools.client.BillsPage;
import org.openapitools.model.BillSummary;
import org.openapitools.model.Category;
import org.openapitools.model.CategoryRequest;
import org.openapitools.model.CategoryUpdateRequest;
import org.openapitools.security.AuthenticatedUser;
import org.openapitools.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CategoryController implements CategoryApi {

    private final CategoryService service;
    private final CategoryMapper mapper;
    private final AuthenticatedUser authenticatedUser;

    public CategoryController(CategoryService service, CategoryMapper mapper, AuthenticatedUser authenticatedUser) {
        this.service = service;
        this.mapper = mapper;
        this.authenticatedUser = authenticatedUser;
    }

    @Override
    public ResponseEntity<Category> createCategory(CategoryRequest request) {
        org.openapitools.entity.Category created = service.create(authenticatedUser.id(), request.getName(),
                request.getDescription(), request.getIsMain(), request.getCategoryMainId().orElse(null));
        return ResponseEntity.created(URI.create("/category/" + created.getId())).body(mapper.toResponse(created));
    }

    @Override
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(mapper.toResponses(service.list(authenticatedUser.id())));
    }

    @Override
    public ResponseEntity<Category> getCategoryById(UUID categoryId) {
        return ResponseEntity.ok(mapper.toResponse(service.get(authenticatedUser.id(), categoryId)));
    }

    @Override
    public ResponseEntity<Category> updateCategoryById(UUID categoryId, CategoryUpdateRequest request) {
        return ResponseEntity.ok(mapper.toResponse(
                service.update(authenticatedUser.id(), categoryId, request.getName(), request.getDescription())));
    }

    @Override
    public ResponseEntity<Category> deleteCategoryById(UUID categoryId) {
        return ResponseEntity.ok(mapper.toResponse(service.deactivate(authenticatedUser.id(), categoryId)));
    }

    @Override
    public ResponseEntity<List<BillSummary>> getBillsByCategoryId(UUID categoryId, Integer page, Integer size) {
        BillsPage result = service.listBills(authenticatedUser.id(), categoryId, page, size);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(result.total()))
                .body(mapper.toBillSummaries(result.content()));
    }
}

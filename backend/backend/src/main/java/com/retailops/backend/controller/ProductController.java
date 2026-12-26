package com.retailops.backend.controller;

import com.retailops.backend.model.Product;
import com.retailops.backend.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService service;
    public ProductController(ProductService service) { this.service = service; }
    public record ProductInput(
        @NotBlank @Size(max=64) String barcode,
        @NotBlank @Size(max=150) String name,
        @NotBlank @Size(max=100) String category,
        @NotNull @DecimalMin("0.00") @Digits(integer=10, fraction=2) BigDecimal price,
        @NotNull @PositiveOrZero Integer stockQuantity
    ) {
        Product entity() { return new Product(barcode.strip(), name.strip(), category.strip(), price, stockQuantity); }
    }
    @GetMapping public List<Product> list() { return service.getAllProducts(); }
    @GetMapping("/{id}") public Product get(@PathVariable Long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductInput input) { return service.create(input.entity()); }
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductInput input) { return service.update(id,input.entity()); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public void conflict() {}
}

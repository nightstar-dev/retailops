package com.retailops.backend.service;

import com.retailops.backend.model.Product;
import com.retailops.backend.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class ProductService {
    private final ProductRepository repository;
    public ProductService(ProductRepository repository) { this.repository = repository; }
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() { return repository.findAll(); }
    @Transactional(readOnly = true)
    public Product get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    public Product create(Product product) { return repository.saveAndFlush(product); }
    public Product update(Long id, Product data) {
        Product product = get(id);
        product.setBarcode(data.getBarcode());
        product.setName(data.getName());
        product.setCategory(data.getCategory());
        product.setPrice(data.getPrice());
        product.setStockQuantity(data.getStockQuantity());
        return repository.saveAndFlush(product);
    }
    public void delete(Long id) { repository.delete(get(id)); repository.flush(); }
}

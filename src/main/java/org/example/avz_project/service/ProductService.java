package org.example.avz_project.service;

import lombok.RequiredArgsConstructor;
import org.example.avz_project.dto.ProductUpdateRequest;
import org.example.avz_project.model.Product;
import org.example.avz_project.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional
    public Product updateProduct(Long id, ProductUpdateRequest request) {
        Product product = productRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Error: Product not found"));

        boolean isModified = false;
        if (request.getName() != null) {
            if (request.getName().trim().isEmpty()) throw new IllegalArgumentException("Error: Product name cannot be empty");
            product.setName(request.getName());
            isModified = true;
        }

        if (request.getBlocked() != null) {
            product.setBlocked(request.getBlocked());
            isModified = true;
        }
        if (!isModified) throw new IllegalArgumentException("Error: No fields to update provided");

        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Error: Product not found"));
        product.setDeleted(true);
        product.setBlocked(true);

        productRepository.save(product);
    }
}
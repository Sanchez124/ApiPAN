package com.example.Api_Panaderia.service;

import com.example.Api_Panaderia.model.Product;
import com.example.Api_Panaderia.repository.ProductRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ShiftService shiftService;

    public ProductService(ProductRepository productRepository, ShiftService shiftService) {
        this.productRepository = productRepository;
        this.shiftService = shiftService;
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && 
            !(authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken)) {
            return authentication.getName();
        }
        return "system";
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(String id) {
        return productRepository.findById(id);
    }

    public Product createProduct(Product product) {
        String username = getCurrentUsername();
        product.setCreatedBy(username);
        product.setCreatedAt(LocalDateTime.now());
        Product saved = productRepository.save(product);

        // Incrementar el contador de productos del turno activo del usuario
        if (!"system".equals(username)) {
            shiftService.incrementProductsAdded(username, 1);
        }

        return saved;
    }

    public Product updateProduct(String id, Product productDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));

        int oldStock = product.getStock();

        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setStock(productDetails.getStock());
        product.setCategory(productDetails.getCategory());
        product.setMinStock(productDetails.getMinStock());
        if (productDetails.getImageUrl() != null) {
            product.setImageUrl(productDetails.getImageUrl());
        }

        Product saved = productRepository.save(product);

        // Si se agregó stock, registrarlo en el turno del usuario activo
        String username = getCurrentUsername();
        if (!"system".equals(username) && saved.getStock() > oldStock) {
            shiftService.incrementProductsAdded(username, 1);
        }

        return saved;
    }

    public void deleteProduct(String id) {
        productRepository.deleteById(id);
    }
}

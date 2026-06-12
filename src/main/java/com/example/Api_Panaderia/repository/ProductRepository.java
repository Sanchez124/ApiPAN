package com.example.Api_Panaderia.repository;

import com.example.Api_Panaderia.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductRepository extends MongoRepository<Product, String> {
}

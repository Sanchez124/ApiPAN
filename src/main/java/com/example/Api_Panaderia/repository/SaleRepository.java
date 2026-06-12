package com.example.Api_Panaderia.repository;

import com.example.Api_Panaderia.model.Sale;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends MongoRepository<Sale, String> {
    List<Sale> findByShiftId(String shiftId);
    List<Sale> findBySellerIdAndCreatedAtBetween(String sellerId, LocalDateTime start, LocalDateTime end);
}

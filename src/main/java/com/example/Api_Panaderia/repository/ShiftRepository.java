package com.example.Api_Panaderia.repository;

import com.example.Api_Panaderia.model.Shift;
import com.example.Api_Panaderia.model.ShiftStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface ShiftRepository extends MongoRepository<Shift, String> {
    Optional<Shift> findByUserIdAndStatus(String userId, ShiftStatus status);
    List<Shift> findByUserId(String userId);
    List<Shift> findByStatus(ShiftStatus status);
}

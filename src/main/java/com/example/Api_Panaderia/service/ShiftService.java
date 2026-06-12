package com.example.Api_Panaderia.service;

import com.example.Api_Panaderia.model.Shift;
import com.example.Api_Panaderia.model.ShiftStatus;
import com.example.Api_Panaderia.repository.ShiftRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ShiftService {

    private final ShiftRepository shiftRepository;

    public ShiftService(ShiftRepository shiftRepository) {
        this.shiftRepository = shiftRepository;
    }

    public Optional<Shift> getActiveShift(String userId) {
        return shiftRepository.findByUserIdAndStatus(userId, ShiftStatus.ACTIVE);
    }

    public Shift startShift(String userId, String username) {
        Optional<Shift> existingShift = getActiveShift(userId);
        if (existingShift.isPresent()) {
            throw new RuntimeException("Ya tienes un turno activo abierto.");
        }
        Shift shift = new Shift(userId, username);
        return shiftRepository.save(shift);
    }

    public Shift endShift(String userId) {
        Shift shift = getActiveShift(userId)
                .orElseThrow(() -> new RuntimeException("No tienes un turno activo para finalizar."));

        shift.setEndTime(LocalDateTime.now());
        shift.setStatus(ShiftStatus.CLOSED);

        return shiftRepository.save(shift);
    }

    public void incrementProductsAdded(String userId, int count) {
        getActiveShift(userId).ifPresent(shift -> {
            shift.setProductsAddedCount(shift.getProductsAddedCount() + count);
            shiftRepository.save(shift);
        });
    }

    public void updateActiveShiftSales(String userId, double amount) {
        getActiveShift(userId).ifPresent(shift -> {
            shift.setSalesCount(shift.getSalesCount() + 1);
            shift.setTotalSalesAmount(shift.getTotalSalesAmount() + amount);
            shiftRepository.save(shift);
        });
    }

    public List<Shift> getAllShifts() {
        return shiftRepository.findAll();
    }
}

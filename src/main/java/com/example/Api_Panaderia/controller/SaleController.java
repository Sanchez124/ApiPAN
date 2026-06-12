package com.example.Api_Panaderia.controller;

import com.example.Api_Panaderia.model.Sale;
import com.example.Api_Panaderia.model.SaleItem;
import com.example.Api_Panaderia.model.Shift;
import com.example.Api_Panaderia.service.SaleService;
import com.example.Api_Panaderia.service.ShiftService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;
    private final ShiftService shiftService;

    public SaleController(SaleService saleService, ShiftService shiftService) {
        this.saleService = saleService;
        this.shiftService = shiftService;
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    @PostMapping
    public ResponseEntity<?> registerSale(@RequestBody List<SaleItem> items) {
        try {
            Sale registeredSale = saleService.registerSale(items);
            return ResponseEntity.ok(registeredSale);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al registrar venta: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Sale>> getAllSales() {
        return ResponseEntity.ok(saleService.getAllSales());
    }

    @GetMapping("/my-shift")
    public ResponseEntity<?> getMyShiftSales() {
        try {
            String username = getCurrentUsername();
            Shift activeShift = shiftService.getActiveShift(username)
                    .orElseThrow(() -> new RuntimeException("No tienes un turno activo abierto."));

            List<Sale> sales = saleService.getSalesByShift(activeShift.getId());
            return ResponseEntity.ok(sales);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}

package com.example.Api_Panaderia.controller;

import com.example.Api_Panaderia.model.Shift;
import com.example.Api_Panaderia.service.ShiftService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/shifts")
public class ShiftController {

    private final ShiftService shiftService;

    public ShiftController(ShiftService shiftService) {
        this.shiftService = shiftService;
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    @PostMapping("/start")
    public ResponseEntity<?> startShift() {
        try {
            String username = getCurrentUsername();
            Shift shift = shiftService.startShift(username, username);
            return ResponseEntity.ok(shift);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al iniciar turno: " + e.getMessage());
        }
    }

    @PostMapping("/end")
    public ResponseEntity<?> endShift() {
        try {
            String username = getCurrentUsername();
            Shift shift = shiftService.endShift(username);
            return ResponseEntity.ok(shift);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al finalizar turno: " + e.getMessage());
        }
    }

    @GetMapping("/active")
    public ResponseEntity<?> getActiveShift() {
        String username = getCurrentUsername();
        return shiftService.getActiveShift(username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).body(null));
    }

    @GetMapping
    public ResponseEntity<List<Shift>> getAllShifts() {
        return ResponseEntity.ok(shiftService.getAllShifts());
    }
}

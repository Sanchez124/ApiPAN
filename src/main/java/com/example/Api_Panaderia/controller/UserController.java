package com.example.Api_Panaderia.controller;

import com.example.Api_Panaderia.model.User;
import com.example.Api_Panaderia.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    private boolean isAdmin(Authentication authentication) {
        if (authentication == null) return false;
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private boolean isSelfOrAdmin(String id, Authentication authentication) {
        if (authentication == null) return false;
        if (isAdmin(authentication)) return true;
        
        String currentUsername = authentication.getName();
        return userService.getUserByUsername(currentUsername)
                .map(user -> user.getId().equals(id))
                .orElse(false);
    }

    @GetMapping
    public ResponseEntity<?> getAllUsers(Authentication authentication) {
        if (!isAdmin(authentication)) {
            return ResponseEntity.status(403).body("Acceso denegado: Solo el Administrador puede listar todos los usuarios.");
        }
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable String id, Authentication authentication) {
        if (!isSelfOrAdmin(id, authentication)) {
            return ResponseEntity.status(403).body("Acceso denegado: No tienes permisos para ver esta información.");
        }
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable String id, @RequestBody User userDetails, Authentication authentication) {
        if (!isSelfOrAdmin(id, authentication)) {
            return ResponseEntity.status(403).body("Acceso denegado: No tienes permisos para modificar este usuario.");
        }
        try {
            // Si no es admin, no permitir cambiar el rol ni el estado activo
            if (!isAdmin(authentication)) {
                User existingUser = userService.getUserById(id)
                        .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
                userDetails.setRole(existingUser.getRole());
                userDetails.setActive(existingUser.isActive());
            }
            User updatedUser = userService.updateUser(id, userDetails);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar usuario: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deactivateUser(@PathVariable String id, Authentication authentication) {
        if (!isAdmin(authentication)) {
            return ResponseEntity.status(403).body("Acceso denegado: Solo el Administrador puede suspender usuarios.");
        }
        try {
            userService.deactivateUser(id);
            return ResponseEntity.ok("Usuario desactivado con éxito.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al desactivar usuario: " + e.getMessage());
        }
    }
}

package com.example.Api_Panaderia.service;

import com.example.Api_Panaderia.model.Product;
import com.example.Api_Panaderia.model.Sale;
import com.example.Api_Panaderia.model.SaleItem;
import com.example.Api_Panaderia.model.Shift;
import com.example.Api_Panaderia.repository.ProductRepository;
import com.example.Api_Panaderia.repository.SaleRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final ShiftService shiftService;

    public SaleService(SaleRepository saleRepository, ProductRepository productRepository, ShiftService shiftService) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.shiftService = shiftService;
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && 
            !(authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken)) {
            return authentication.getName();
        }
        throw new RuntimeException("Usuario no autenticado");
    }

    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    public List<Sale> getSalesByShift(String shiftId) {
        return saleRepository.findByShiftId(shiftId);
    }

    public Sale registerSale(List<SaleItem> items) {
        String username = getCurrentUsername();

        // Verificar que el usuario tenga un turno activo
        Shift activeShift = shiftService.getActiveShift(username)
                .orElseThrow(() -> new RuntimeException("Debe iniciar su turno (Shift) antes de realizar una venta."));

        double totalAmount = 0.0;
        List<SaleItem> processedItems = new ArrayList<>();

        for (SaleItem item : items) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + item.getProductId()));

            // Validar stock
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("Stock insuficiente para el producto: " + product.getName() + 
                        " (Stock disponible: " + product.getStock() + ")");
            }

            // Restar stock
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);

            // Asegurar que el nombre y precio estén actualizados
            item.setProductName(product.getName());
            item.setPrice(product.getPrice());

            totalAmount += item.getPrice() * item.getQuantity();
            processedItems.add(item);
        }

        Sale sale = new Sale();
        sale.setItems(processedItems);
        sale.setTotalAmount(totalAmount);
        sale.setSellerId(username);
        sale.setSellerUsername(username);
        sale.setShiftId(activeShift.getId());
        sale.setCreatedAt(LocalDateTime.now());

        Sale savedSale = saleRepository.save(sale);

        // Actualizar estadísticas del turno actual
        shiftService.updateActiveShiftSales(username, totalAmount);

        return savedSale;
    }
}

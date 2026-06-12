package com.example.Api_Panaderia.dto;

import com.example.Api_Panaderia.model.SaleItem;
import java.util.List;

public class SaleRequest {
    private List<SaleItem> items;

    public SaleRequest() {
    }

    public SaleRequest(List<SaleItem> items) {
        this.items = items;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items;
    }
}

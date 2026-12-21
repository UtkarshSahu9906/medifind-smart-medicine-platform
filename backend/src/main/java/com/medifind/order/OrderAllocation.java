package com.medifind.order;

import com.medifind.inventory.Inventory;

public class OrderAllocation {

    private final Inventory inventory;
    private final Integer quantity;

    public OrderAllocation(Inventory inventory, Integer quantity) {
        this.inventory = inventory;
        this.quantity = quantity;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Integer getQuantity() {
        return quantity;
    }
}
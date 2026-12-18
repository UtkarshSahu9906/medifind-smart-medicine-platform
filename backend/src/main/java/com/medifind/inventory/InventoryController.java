package com.medifind.inventory;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryResponse addInventory(
            @Valid @RequestBody InventoryRequest request
    ) {
        return inventoryService.addInventory(request);
    }

    @GetMapping("/my")
    public List<InventoryResponse> getMyInventory() {
        return inventoryService.getMyInventory();
    }

    @PutMapping("/{inventoryId}")
    public InventoryResponse updateInventory(
            @PathVariable Long inventoryId,
            @Valid @RequestBody InventoryRequest request
    ) {
        return inventoryService.updateInventory(inventoryId, request);
    }

    @PatchMapping("/{inventoryId}/activate")
    public InventoryResponse activateInventory(
            @PathVariable Long inventoryId
    ) {
        return inventoryService.updateInventoryStatus(inventoryId, true);
    }

    @PatchMapping("/{inventoryId}/deactivate")
    public InventoryResponse deactivateInventory(
            @PathVariable Long inventoryId
    ) {
        return inventoryService.updateInventoryStatus(inventoryId, false);
    }
}
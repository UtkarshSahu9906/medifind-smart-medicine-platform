package com.medifind.order;

import com.medifind.inventory.InventoryRepository;
import com.medifind.pharmacy.PharmacyRepository;
import com.medifind.user.UserRepository;
import com.medifind.prescription.Prescription;
import com.medifind.prescription.PrescriptionRepository;
import com.medifind.prescription.PrescriptionStatus;
import org.springframework.stereotype.Service;
import com.medifind.user.Role;
import com.medifind.user.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.HashSet;
import java.util.Set;
import com.medifind.inventory.Inventory;
import com.medifind.pharmacy.PharmacyStatus;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;
import java.util.Map;
import com.medifind.pharmacy.Pharmacy;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.math.BigDecimal;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderPharmacyRepository orderPharmacyRepository;
    private final OrderPharmacyItemRepository orderPharmacyItemRepository;
    private final InventoryRepository inventoryRepository;
    private final PharmacyRepository pharmacyRepository;
    private final UserRepository userRepository;
    private final PrescriptionRepository prescriptionRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderPharmacyRepository orderPharmacyRepository,
            OrderPharmacyItemRepository orderPharmacyItemRepository,
            InventoryRepository inventoryRepository,
            PharmacyRepository pharmacyRepository,
            UserRepository userRepository,
            PrescriptionRepository prescriptionRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderPharmacyRepository = orderPharmacyRepository;
        this.orderPharmacyItemRepository = orderPharmacyItemRepository;
        this.inventoryRepository = inventoryRepository;
        this.pharmacyRepository = pharmacyRepository;
        this.userRepository = userRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    private User getAuthenticatedCustomer() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalArgumentException("Customer is not authenticated");
        }

        String email = authentication.getName();

        User customer = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer account not found"));

        if (!customer.isActive()) {
            throw new IllegalArgumentException("Customer account is inactive");
        }

        if (customer.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException("Only customers can place orders");
        }

        return customer;
    }
    private void validateOrderRequest(OrderCreateRequest request) {

        if (request == null || request.getMedicines() == null
                || request.getMedicines().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one medicine is required"
            );
        }

        if (request.getDeliveryAddress() == null
                || request.getDeliveryAddress().isBlank()) {
            throw new IllegalArgumentException(
                    "Delivery address is required"
            );
        }

        Set<Long> medicineIds = new HashSet<>();

        for (OrderCreateRequest.OrderMedicineRequest item
                : request.getMedicines()) {

            if (item.getMedicineId() == null || item.getMedicineId() <= 0) {
                throw new IllegalArgumentException("Invalid medicine ID");
            }

            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Invalid medicine quantity");
            }

            if (!medicineIds.add(item.getMedicineId())) {
                throw new IllegalArgumentException(
                        "Duplicate medicine IDs are not allowed"
                );
            }
        }
    }
    private List<Inventory> lockEligibleInventory(
            List<OrderCreateRequest.OrderMedicineRequest> requestedMedicines
    ) {

        List<Long> medicineIds = requestedMedicines.stream()
                .map(OrderCreateRequest.OrderMedicineRequest::getMedicineId)
                .sorted()
                .toList();

        List<Inventory> inventoryItems =
                inventoryRepository.findAllEligibleInventory();

        List<Long> inventoryIds = inventoryItems.stream()
                .filter(item -> medicineIds.contains(item.getMedicine().getId()))
                .map(Inventory::getId)
                .sorted()
                .toList();

        if (inventoryIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "No eligible pharmacy inventory found"
            );
        }

        List<Inventory> lockedInventory =
                inventoryRepository.findAllByIdInForUpdate(inventoryIds);

        Set<Long> requestedIds = Set.copyOf(medicineIds);

        List<Inventory> eligibleInventory = lockedInventory.stream()
                .filter(item -> requestedIds.contains(item.getMedicine().getId()))
                .filter(item -> item.getMedicine().isActive())
                .filter(item -> item.isActive())
                .filter(item -> item.getAvailableQuantity() > 0)
                .filter(item -> item.getPharmacy().getStatus()
                        == PharmacyStatus.VERIFIED)
                .toList();

        if (eligibleInventory.isEmpty()) {
            throw new IllegalArgumentException(
                    "No eligible pharmacy inventory found"
            );
        }

        return eligibleInventory;
    }
    private Map<Long, Integer> createRemainingQuantities(
            List<OrderCreateRequest.OrderMedicineRequest> medicines
    ) {

        Map<Long, Integer> remaining = new LinkedHashMap<>();

        for (OrderCreateRequest.OrderMedicineRequest item : medicines) {
            remaining.put(item.getMedicineId(), item.getQuantity());
        }

        return remaining;
    }
    private Map<Long, List<Inventory>> groupInventoryByPharmacy(
            List<Inventory> inventoryItems
    ) {

        Map<Long, List<Inventory>> groupedInventory =
                new LinkedHashMap<>();

        for (Inventory inventory : inventoryItems) {

            Long pharmacyId = inventory.getPharmacy().getId();

            groupedInventory
                    .computeIfAbsent(pharmacyId, key -> new ArrayList<>())
                    .add(inventory);
        }

        return groupedInventory;
    }
    private Long selectBestPharmacy(
            Map<Long, List<Inventory>> groupedInventory,
            Map<Long, Integer> remainingQuantities
    ) {

        Long bestPharmacyId = null;
        int bestFulfillableQuantity = 0;

        for (Map.Entry<Long, List<Inventory>> entry
                : groupedInventory.entrySet()) {

            int fulfillableQuantity = 0;

            for (Inventory inventory : entry.getValue()) {

                Long medicineId = inventory.getMedicine().getId();

                int remaining = remainingQuantities.getOrDefault(
                        medicineId, 0
                );

                int allocated = Math.min(
                        remaining,
                        inventory.getAvailableQuantity()
                );

                fulfillableQuantity += allocated;
            }

            if (fulfillableQuantity > bestFulfillableQuantity) {
                bestFulfillableQuantity = fulfillableQuantity;
                bestPharmacyId = entry.getKey();
            }
        }

        return bestPharmacyId;
    }
    private void allocateFromPharmacy(
            List<Inventory> pharmacyInventory,
            Map<Long, Integer> remainingQuantities
    ) {

        for (Inventory inventory : pharmacyInventory) {

            Long medicineId = inventory.getMedicine().getId();

            int remaining = remainingQuantities.getOrDefault(
                    medicineId, 0
            );

            if (remaining <= 0) {
                continue;
            }

            int allocated = Math.min(
                    remaining,
                    inventory.getAvailableQuantity()
            );

            remainingQuantities.put(
                    medicineId,
                    remaining - allocated
            );
        }
    }
    private List<OrderAllocation> calculateAllocations(
            List<Inventory> inventoryItems,
            Map<Long, Integer> remainingQuantities
    ) {

        Map<Long, List<Inventory>> groupedInventory =
                groupInventoryByPharmacy(inventoryItems);

        List<OrderAllocation> allocations = new ArrayList<>();

        while (remainingQuantities.values().stream()
                .anyMatch(quantity -> quantity > 0)) {

            Long bestPharmacyId = selectBestPharmacy(
                    groupedInventory,
                    remainingQuantities
            );

            if (bestPharmacyId == null) {
                break;
            }

            List<Inventory> selectedInventory =
                    groupedInventory.get(bestPharmacyId);

            for (Inventory inventory : selectedInventory) {

                Long medicineId = inventory.getMedicine().getId();

                int remaining = remainingQuantities.getOrDefault(
                        medicineId, 0
                );

                if (remaining <= 0) {
                    continue;
                }

                int allocated = Math.min(
                        remaining,
                        inventory.getAvailableQuantity()
                );

                if (allocated > 0) {

                    allocations.add(
                            new OrderAllocation(inventory, allocated)
                    );

                    remainingQuantities.put(
                            medicineId,
                            remaining - allocated
                    );
                }
            }

            groupedInventory.remove(bestPharmacyId);
        }

        boolean fullyAvailable = remainingQuantities.values().stream()
                .allMatch(quantity -> quantity == 0);

        if (!fullyAvailable) {
            throw new IllegalArgumentException(
                    "Requested medicine quantities are not fully available"
            );
        }

        return allocations;
    }
    private BigDecimal calculateTotalAmount(
            List<OrderAllocation> allocations
    ) {

        BigDecimal total = BigDecimal.ZERO;

        for (OrderAllocation allocation : allocations) {

            BigDecimal subtotal = allocation.getInventory()
                    .getPrice()
                    .multiply(BigDecimal.valueOf(allocation.getQuantity()));

            total = total.add(subtotal);
        }

        return total;
    }
    private Map<Long, List<OrderAllocation>> groupAllocationsByPharmacy(
            List<OrderAllocation> allocations
    ) {

        Map<Long, List<OrderAllocation>> grouped =
                new LinkedHashMap<>();

        for (OrderAllocation allocation : allocations) {

            Long pharmacyId = allocation.getInventory()
                    .getPharmacy()
                    .getId();

            grouped.computeIfAbsent(
                    pharmacyId,
                    key -> new ArrayList<>()
            ).add(allocation);
        }

        return grouped;
    }
    private List<OrderItem> createOrderItems(
            Order order,
            List<OrderCreateRequest.OrderMedicineRequest> requestedMedicines,
            List<OrderAllocation> allocations
    ) {

        Map<Long, Integer> allocatedQuantities = new LinkedHashMap<>();

        for (OrderAllocation allocation : allocations) {

            Long medicineId = allocation.getInventory()
                    .getMedicine()
                    .getId();

            allocatedQuantities.merge(
                    medicineId,
                    allocation.getQuantity(),
                    Integer::sum
            );
        }

        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderCreateRequest.OrderMedicineRequest request
                : requestedMedicines) {

            Long medicineId = request.getMedicineId();

            int allocatedQuantity = allocatedQuantities.getOrDefault(
                    medicineId, 0
            );

            if (allocatedQuantity != request.getQuantity()) {
                throw new IllegalArgumentException(
                        "Medicine allocation does not match requested quantity"
                );
            }

            OrderItem item = new OrderItem();

            item.setMedicine(
                    allocations.stream()
                            .filter(allocation ->
                                    allocation.getInventory()
                                            .getMedicine()
                                            .getId()
                                            .equals(medicineId))
                            .findFirst()
                            .orElseThrow()
                            .getInventory()
                            .getMedicine()
            );

            if (request.getPrescriptionId() != null) {
                Prescription prescription = prescriptionRepository
                        .findByIdAndCustomerIdAndMedicineIdAndStatus(
                                request.getPrescriptionId(),
                                order.getCustomer().getId(),
                                medicineId,
                                PrescriptionStatus.APPROVED
                        )
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Approved prescription is invalid"
                        ));

                item.setPrescription(prescription);
            }

            item.setQuantity(request.getQuantity());

            BigDecimal weightedTotal = allocations.stream()
                    .filter(allocation ->
                            allocation.getInventory()
                                    .getMedicine()
                                    .getId()
                                    .equals(medicineId))
                    .map(allocation ->
                            allocation.getInventory().getPrice()
                                    .multiply(BigDecimal.valueOf(
                                            allocation.getQuantity()
                                    ))
                    )
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal averageUnitPrice = weightedTotal.divide(
                    BigDecimal.valueOf(request.getQuantity()),
                    2,
                    java.math.RoundingMode.HALF_UP
            );

            item.setUnitPrice(averageUnitPrice);
            item.setSubtotal(weightedTotal);

            orderItems.add(item);
        }

        order.setItems(orderItems);

        return orderItems;
    }
    private Map<Long, OrderPharmacy> createOrderPharmacies(
            Order order,
            Map<Long, List<OrderAllocation>> groupedAllocations
    ) {

        Map<Long, OrderPharmacy> pharmacyOrders = new LinkedHashMap<>();

        for (Map.Entry<Long, List<OrderAllocation>> entry
                : groupedAllocations.entrySet()) {

            List<OrderAllocation> allocations = entry.getValue();

            Pharmacy pharmacy = allocations.get(0)
                    .getInventory()
                    .getPharmacy();

            BigDecimal subtotal = allocations.stream()
                    .map(allocation ->
                            allocation.getInventory()
                                    .getPrice()
                                    .multiply(BigDecimal.valueOf(
                                            allocation.getQuantity()
                                    ))
                    )
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            OrderPharmacy orderPharmacy = new OrderPharmacy();

            orderPharmacy.setOrder(order);
            orderPharmacy.setPharmacy(pharmacy);
            orderPharmacy.setSubtotal(subtotal);

            OrderPharmacy savedOrderPharmacy =
                    orderPharmacyRepository.save(orderPharmacy);

            pharmacyOrders.put(
                    entry.getKey(),
                    savedOrderPharmacy
            );
        }

        return pharmacyOrders;
    }
    private void createOrderPharmacyItems(
            Map<Long, List<OrderAllocation>> groupedAllocations,
            Map<Long, OrderPharmacy> pharmacyOrders,
            List<OrderItem> orderItems
    ) {

        Map<Long, OrderItem> orderItemMap = new LinkedHashMap<>();

        for (OrderItem item : orderItems) {
            orderItemMap.put(
                    item.getMedicine().getId(),
                    item
            );
        }

        for (Map.Entry<Long, List<OrderAllocation>> entry
                : groupedAllocations.entrySet()) {

            Long pharmacyId = entry.getKey();

            OrderPharmacy orderPharmacy =
                    pharmacyOrders.get(pharmacyId);

            for (OrderAllocation allocation : entry.getValue()) {

                Long medicineId = allocation.getInventory()
                        .getMedicine()
                        .getId();

                OrderItem orderItem = orderItemMap.get(medicineId);

                BigDecimal unitPrice =
                        allocation.getInventory().getPrice();

                BigDecimal subtotal = unitPrice.multiply(
                        BigDecimal.valueOf(allocation.getQuantity())
                );

                OrderPharmacyItem item = new OrderPharmacyItem();

                item.setOrderPharmacy(orderPharmacy);
                item.setOrderItem(orderItem);
                item.setAllocatedQuantity(allocation.getQuantity());
                item.setUnitPrice(unitPrice);
                item.setSubtotal(subtotal);

                orderPharmacyItemRepository.save(item);
            }
        }
    }
    private void reduceInventoryStock(List<OrderAllocation> allocations) {

        for (OrderAllocation allocation : allocations) {

            Inventory inventory = allocation.getInventory();

            int remainingStock = inventory.getAvailableQuantity()
                    - allocation.getQuantity();

            if (remainingStock < 0) {
                throw new IllegalArgumentException(
                        "Insufficient stock for medicine: "
                                + inventory.getMedicine().getName()
                );
            }

            inventory.setAvailableQuantity(remainingStock);
        }

        inventoryRepository.saveAll(
                allocations.stream()
                        .map(OrderAllocation::getInventory)
                        .distinct()
                        .toList()
        );
    }
    private BigDecimal calculateOrderTotal(
            List<OrderPharmacy> pharmacyOrders
    ) {

        return pharmacyOrders.stream()
                .map(OrderPharmacy::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {

        validateOrderRequest(request);

        User customer = getAuthenticatedCustomer();

        List<Inventory> eligibleInventory =
                lockEligibleInventory(request.getMedicines());

        for (OrderCreateRequest.OrderMedicineRequest item
                : request.getMedicines()) {

            boolean requiresPrescription = eligibleInventory.stream()
                    .anyMatch(inventory ->
                            inventory.getMedicine().getId()
                                    .equals(item.getMedicineId())
                                    && inventory.getMedicine().isPrescriptionRequired()
                    );

            if (requiresPrescription) {
                if (item.getPrescriptionId() == null
                        || !prescriptionRepository
                        .existsByIdAndCustomerIdAndMedicineIdAndStatus(
                                item.getPrescriptionId(),
                                customer.getId(),
                                item.getMedicineId(),
                                PrescriptionStatus.APPROVED
                        )) {
                    throw new IllegalArgumentException(
                            "A valid approved prescription is required for medicine ID "
                                    + item.getMedicineId()
                    );
                }
            } else if (item.getPrescriptionId() != null) {
                throw new IllegalArgumentException(
                        "Prescription ID supplied for a medicine that does not require one"
                );
            }
        }

        Map<Long, Integer> remainingQuantities =
                createRemainingQuantities(request.getMedicines());

        List<OrderAllocation> allocations =
                calculateAllocations(
                        eligibleInventory,
                        remainingQuantities
                );

        BigDecimal totalAmount = calculateTotalAmount(allocations);

        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus(OrderStatus.PENDING);
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setDeliveryLatitude(request.getDeliveryLatitude());
        order.setDeliveryLongitude(request.getDeliveryLongitude());
        order.setTotalAmount(totalAmount);

        List<OrderItem> orderItems = createOrderItems(
                order,
                request.getMedicines(),
                allocations
        );

        Order savedOrder = orderRepository.save(order);

        Map<Long, List<OrderAllocation>> groupedAllocations =
                groupAllocationsByPharmacy(allocations);

        Map<Long, OrderPharmacy> pharmacyOrders =
                createOrderPharmacies(savedOrder, groupedAllocations);

        createOrderPharmacyItems(
                groupedAllocations,
                pharmacyOrders,
                orderItems
        );

        reduceInventoryStock(allocations);

        List<OrderPharmacy> savedPharmacyOrders =
                new ArrayList<>(pharmacyOrders.values());

        savedOrder.setTotalAmount(
                calculateOrderTotal(savedPharmacyOrders)
        );

        orderRepository.save(savedOrder);

        return buildOrderResponse(savedOrder, savedPharmacyOrders);
    }
    private OrderResponse buildOrderResponse(
            Order order,
            List<OrderPharmacy> pharmacyOrders
    ) {

        List<OrderResponse.OrderPharmacyResponse> pharmacyResponses =
                new ArrayList<>();

        for (OrderPharmacy pharmacyOrder : pharmacyOrders) {

            List<OrderPharmacyItem> pharmacyItems =
                    orderPharmacyItemRepository.findByOrderPharmacyId(
                            pharmacyOrder.getId()
                    );

            List<OrderResponse.OrderMedicineResponse> medicineResponses =
                    pharmacyItems.stream()
                            .map(item ->
                                    new OrderResponse.OrderMedicineResponse(
                                            item.getOrderItem()
                                                    .getMedicine().getId(),
                                            item.getOrderItem()
                                                    .getMedicine().getName(),
                                            item.getAllocatedQuantity(),
                                            item.getUnitPrice(),
                                            item.getSubtotal()
                                    )
                            )
                            .toList();

            pharmacyResponses.add(
                    new OrderResponse.OrderPharmacyResponse(
                            pharmacyOrder.getPharmacy().getId(),
                            pharmacyOrder.getPharmacy().getPharmacyName(),
                            pharmacyOrder.getSubtotal(),
                            medicineResponses
                    )
            );
        }

        return new OrderResponse(
                order.getId(),
                order.getStatus().name(),
                order.getTotalAmount(),
                order.getDeliveryAddress(),
                order.getCreatedAt(),
                pharmacyResponses
        );
    }
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders() {

        User customer = getAuthenticatedCustomer();

        List<Order> orders = orderRepository.findByCustomerId(
                customer.getId()
        );

        List<OrderResponse> responses = new ArrayList<>();

        for (Order order : orders) {

            List<OrderPharmacy> pharmacyOrders =
                    orderPharmacyRepository.findByOrderId(order.getId());

            responses.add(
                    buildOrderResponse(order, pharmacyOrders)
            );
        }

        return responses;
    }

}
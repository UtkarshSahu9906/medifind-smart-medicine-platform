package com.medifind.search.algorithm;

import com.medifind.inventory.Inventory;
import com.medifind.inventory.InventoryRepository;
import com.medifind.pharmacy.Pharmacy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class PharmacyMatchingService {

    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public PharmacyMatchResponse findBestPharmacyCombination(
            PharmacyMatchRequest request
    ) {
        validateRequest(request);

        List<PharmacyMatchCandidate> candidates =
                buildCandidates(request);

        Map<Long, Integer> remainingQuantities =
                buildRemainingQuantities(request);

        Map<Long, Integer> requestedQuantities = new LinkedHashMap<>();

        for (MedicineRequestItem item : request.getMedicines()) {
            requestedQuantities.put(
                    item.getMedicineId(),
                    item.getQuantity()
            );
        }

        List<PharmacyMatchItem> selectedPharmacies =
                new ArrayList<>();

        BigDecimal totalMedicineCost = BigDecimal.ZERO;

        while (!candidates.isEmpty()) {

            PharmacyMatchCandidate bestCandidate =
                    selectBestCandidate(candidates, remainingQuantities);

            if (bestCandidate == null) {
                break;
            }

            // Prevent selecting the same pharmacy again.
            candidates.remove(bestCandidate);

            PharmacyMatchItem matchItem =
                    buildPharmacyMatchItem(
                            bestCandidate,
                            remainingQuantities,
                            requestedQuantities
                    );

            selectedPharmacies.add(matchItem);

            totalMedicineCost = totalMedicineCost.add(
                    matchItem.getTotalPrice()
            );

            boolean allFulfilled = remainingQuantities.values()
                    .stream()
                    .allMatch(quantity -> quantity == 0);

            if (allFulfilled) {
                break;
            }
        }

        boolean fullyAvailable = remainingQuantities.values()
                .stream()
                .allMatch(quantity -> quantity == 0);

        List<MedicineMatchSummary> medicineSummary =
                buildMedicineSummary(requestedQuantities, remainingQuantities);

        return new PharmacyMatchResponse(
                fullyAvailable,
                selectedPharmacies.size(),
                totalMedicineCost,
                selectedPharmacies,
                medicineSummary
        );
    }
    private void validateRequest(PharmacyMatchRequest request) {

        if (request == null || request.getMedicines() == null
                || request.getMedicines().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one medicine is required"
            );
        }

        Set<Long> medicineIds = new HashSet<>();

        for (MedicineRequestItem item : request.getMedicines()) {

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
    private List<PharmacyMatchCandidate> buildCandidates(
            PharmacyMatchRequest request
    ) {

        Set<Long> requestedMedicineIds = request.getMedicines()
                .stream()
                .map(MedicineRequestItem::getMedicineId)
                .collect(Collectors.toSet());

        List<Inventory> eligibleInventory =
                inventoryRepository.findAllEligibleInventory();

        Map<Long, PharmacyMatchCandidate> candidates = new LinkedHashMap<>();

        for (Inventory inventory : eligibleInventory) {

            Long medicineId = inventory.getMedicine().getId();

            // Ignore medicines that the customer did not request.
            if (!requestedMedicineIds.contains(medicineId)) {
                continue;
            }

            Pharmacy pharmacy = inventory.getPharmacy();

            double distance = DistanceCalculator.calculateDistance(
                    request.getCustomerLatitude(),
                    request.getCustomerLongitude(),
                    pharmacy.getLatitude(),
                    pharmacy.getLongitude()
            );

            PharmacyMatchCandidate candidate = candidates.computeIfAbsent(
                    pharmacy.getId(),
                    id -> new PharmacyMatchCandidate(pharmacy, distance)
            );

            candidate.addInventory(inventory);
        }

        return new ArrayList<>(candidates.values());
    }
    private PharmacyMatchCandidate selectBestCandidate(
            List<PharmacyMatchCandidate> candidates,
            Map<Long, Integer> remainingQuantities
    ) {

        PharmacyMatchCandidate bestCandidate = null;
        int bestUnits = 0;
        BigDecimal bestCost = null;

        for (PharmacyMatchCandidate candidate : candidates) {

            int fulfillableUnits = 0;
            BigDecimal candidateCost = BigDecimal.ZERO;

            for (Inventory inventory : candidate.getAvailableInventory()) {

                Long medicineId = inventory.getMedicine().getId();

                int remaining = remainingQuantities.getOrDefault(
                        medicineId, 0
                );

                if (remaining <= 0) {
                    continue;
                }

                int allocated = Math.min(
                        inventory.getAvailableQuantity(),
                        remaining
                );

                fulfillableUnits += allocated;

                candidateCost = candidateCost.add(
                        inventory.getPrice().multiply(
                                BigDecimal.valueOf(allocated)
                        )
                );
            }

            if (fulfillableUnits == 0) {
                continue;
            }

            boolean betterCandidate =
                    bestCandidate == null
                            || fulfillableUnits > bestUnits
                            || (fulfillableUnits == bestUnits
                            && candidate.getDistanceKm()
                            < bestCandidate.getDistanceKm())
                            || (fulfillableUnits == bestUnits
                            && Double.compare(
                            candidate.getDistanceKm(),
                            bestCandidate.getDistanceKm()
                    ) == 0
                            && candidateCost.compareTo(bestCost) < 0);
            if (betterCandidate) {
                bestCandidate = candidate;
                bestUnits = fulfillableUnits;
                bestCost = candidateCost;
            }
        }

        return bestCandidate;
    }
    private List<MatchedMedicineItem> allocateMedicines(
            PharmacyMatchCandidate candidate,
            Map<Long, Integer> remainingQuantities,
            Map<Long, Integer> requestedQuantities
    ) {

        List<MatchedMedicineItem> matchedMedicines = new ArrayList<>();

        for (Inventory inventory : candidate.getAvailableInventory()) {

            Long medicineId = inventory.getMedicine().getId();

            int remaining = remainingQuantities.getOrDefault(
                    medicineId, 0
            );

            if (remaining <= 0) {
                continue;
            }

            int allocated = Math.min(
                    inventory.getAvailableQuantity(),
                    remaining
            );

            if (allocated <= 0) {
                continue;
            }

            BigDecimal unitPrice = inventory.getPrice();

            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(allocated)
            );

            matchedMedicines.add(
                    new MatchedMedicineItem(
                            medicineId,
                            inventory.getMedicine().getName(),
                            requestedQuantities.get(medicineId),
                            allocated,
                            unitPrice,
                            subtotal
                    )
            );

            remainingQuantities.put(
                    medicineId,
                    remaining - allocated
            );
        }

        return matchedMedicines;
    }
    private PharmacyMatchItem buildPharmacyMatchItem(
            PharmacyMatchCandidate candidate,
            Map<Long, Integer> remainingQuantities,
            Map<Long, Integer> requestedQuantities
    ) {

        List<MatchedMedicineItem> matchedMedicines =
                allocateMedicines(
                        candidate,
                        remainingQuantities,
                        requestedQuantities
                );

        BigDecimal totalPrice = matchedMedicines.stream()
                .map(MatchedMedicineItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Pharmacy pharmacy = candidate.getPharmacy();

        return new PharmacyMatchItem(
                pharmacy.getId(),
                pharmacy.getPharmacyName(),
                pharmacy.getAddress(),
                pharmacy.getCity(),
                candidate.getDistanceKm(),
                totalPrice,
                matchedMedicines
        );
    }
    private Map<Long, Integer> buildRemainingQuantities(
            PharmacyMatchRequest request
    ) {

        Map<Long, Integer> remainingQuantities = new LinkedHashMap<>();

        for (MedicineRequestItem item : request.getMedicines()) {

            remainingQuantities.put(
                    item.getMedicineId(),
                    item.getQuantity()
            );
        }

        return remainingQuantities;
    }
    private List<MedicineMatchSummary> buildMedicineSummary(
            Map<Long, Integer> requestedQuantities,
            Map<Long, Integer> remainingQuantities
    ) {
        List<MedicineMatchSummary> summaries = new ArrayList<>();

        requestedQuantities.forEach((medicineId, requestedQuantity) -> {

            int remainingQuantity =
                    remainingQuantities.getOrDefault(medicineId, 0);

            int allocatedQuantity =
                    requestedQuantity - remainingQuantity;

            summaries.add(new MedicineMatchSummary(
                    medicineId,
                    requestedQuantity,
                    allocatedQuantity
            ));
        });

        return summaries;
    }
}
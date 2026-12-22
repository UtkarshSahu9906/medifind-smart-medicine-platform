package com.medifind.delivery;

import com.medifind.order.OrderPharmacy;
import com.medifind.order.OrderPharmacyRepository;
import com.medifind.order.OrderStatus;
import com.medifind.search.algorithm.DistanceCalculator;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class DeliveryAssignmentService {

    private final DeliveryAssignmentRepository assignmentRepository;
    private final DeliveryAgentRepository agentRepository;
    private final OrderPharmacyRepository orderPharmacyRepository;

    public DeliveryAssignmentService(
            DeliveryAssignmentRepository assignmentRepository,
            DeliveryAgentRepository agentRepository,
            OrderPharmacyRepository orderPharmacyRepository
    ) {
        this.assignmentRepository = assignmentRepository;
        this.agentRepository = agentRepository;
        this.orderPharmacyRepository = orderPharmacyRepository;
    }

    @Transactional
    public DeliveryAssignmentResponse assignAgent(Long orderPharmacyId) {

        OrderPharmacy orderPharmacy =
                orderPharmacyRepository.findByIdForUpdate(orderPharmacyId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Order pharmacy not found"
                                )
                        );

        if (orderPharmacy.getOrder().getStatus()
                != OrderStatus.READY_FOR_PICKUP) {
            throw new IllegalArgumentException(
                    "Order must be READY_FOR_PICKUP before delivery assignment"
            );
        }

        if (assignmentRepository.existsByOrderPharmacyId(orderPharmacyId)) {
            throw new IllegalArgumentException(
                    "Delivery agent is already assigned to this order"
            );
        }

        List<DeliveryAgent> availableAgents =
                agentRepository.findAvailableAgentsWithCapacity(
                        DeliveryStatus.AVAILABLE
                );

        if (availableAgents.isEmpty()) {
            throw new IllegalArgumentException(
                    "No available delivery agent with remaining capacity"
            );
        }

        Double pharmacyLatitude =
                orderPharmacy.getPharmacy().getLatitude();

        Double pharmacyLongitude =
                orderPharmacy.getPharmacy().getLongitude();

        DeliveryAgent nearestAgent = availableAgents.stream()
                .min(Comparator.comparingDouble(agent ->
                        DistanceCalculator.calculateDistance(
                                agent.getLatitude(),
                                agent.getLongitude(),
                                pharmacyLatitude,
                                pharmacyLongitude
                        )
                ))
                .orElseThrow();

        DeliveryAgent lockedAgent =
                agentRepository.findByIdForUpdate(nearestAgent.getId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Delivery agent not found"
                                )
                        );

        if (lockedAgent.getStatus() != DeliveryStatus.AVAILABLE
                || lockedAgent.getCurrentLoad()
                >= lockedAgent.getMaxCapacity()) {
            throw new IllegalArgumentException(
                    "Selected delivery agent is no longer available"
            );
        }

        double distanceKm = DistanceCalculator.calculateDistance(
                lockedAgent.getLatitude(),
                lockedAgent.getLongitude(),
                pharmacyLatitude,
                pharmacyLongitude
        );

        DeliveryAssignment assignment = new DeliveryAssignment();

        assignment.setDeliveryAgent(lockedAgent);
        assignment.setOrderPharmacy(orderPharmacy);
        assignment.setStatus(DeliveryStatus.ASSIGNED);

        DeliveryAssignment savedAssignment =
                assignmentRepository.save(assignment);

        lockedAgent.setCurrentLoad(
                lockedAgent.getCurrentLoad() + 1
        );

        if (lockedAgent.getCurrentLoad()
                >= lockedAgent.getMaxCapacity()) {
            lockedAgent.setStatus(DeliveryStatus.ASSIGNED);
        }

        return mapToResponse(savedAssignment, distanceKm);
    }

    private DeliveryAssignmentResponse mapToResponse(
            DeliveryAssignment assignment,
            Double distanceKm
    ) {

        OrderPharmacy orderPharmacy =
                assignment.getOrderPharmacy();

        DeliveryAgent agent =
                assignment.getDeliveryAgent();

        return new DeliveryAssignmentResponse(
                assignment.getId(),
                orderPharmacy.getId(),
                orderPharmacy.getOrder().getId(),
                orderPharmacy.getPharmacy().getId(),
                orderPharmacy.getPharmacy().getPharmacyName(),
                agent.getId(),
                agent.getFullName(),
                assignment.getStatus(),
                distanceKm,
                assignment.getAssignedAt()
        );
    }
}
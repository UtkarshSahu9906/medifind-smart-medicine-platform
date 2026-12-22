package com.medifind.delivery;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeliveryStatusService {

    private final DeliveryAssignmentRepository assignmentRepository;
    private final DeliveryAgentRepository agentRepository;

    public DeliveryStatusService(
            DeliveryAssignmentRepository assignmentRepository,
            DeliveryAgentRepository agentRepository
    ) {
        this.assignmentRepository = assignmentRepository;
        this.agentRepository = agentRepository;
    }

    @Transactional
    public DeliveryStatus updateStatus(
            Long assignmentId,
            DeliveryStatus newStatus
    ) {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Delivery status is required"
            );
        }

        DeliveryAssignment assignment =
                assignmentRepository.findByIdForUpdate(assignmentId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Delivery assignment not found"
                                )
                        );

        DeliveryStatus currentStatus = assignment.getStatus();

        boolean validTransition = switch (currentStatus) {
            case ASSIGNED ->
                    newStatus == DeliveryStatus.GOING_TO_PHARMACY;

            case GOING_TO_PHARMACY ->
                    newStatus == DeliveryStatus.PICKED_UP;

            case PICKED_UP ->
                    newStatus == DeliveryStatus.GOING_TO_CUSTOMER;

            case GOING_TO_CUSTOMER ->
                    newStatus == DeliveryStatus.DELIVERED;

            default -> false;
        };

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid delivery status transition: "
                    + currentStatus + " -> " + newStatus
            );
        }

        if (newStatus == DeliveryStatus.DELIVERED) {

            DeliveryAgent agent =
                    agentRepository.findByIdForUpdate(
                            assignment.getDeliveryAgent().getId()
                    ).orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Delivery agent not found"
                            )
                    );

            if (agent.getCurrentLoad() <= 0) {
                throw new IllegalArgumentException(
                        "Delivery agent load is already zero"
                );
            }

            agent.setCurrentLoad(agent.getCurrentLoad() - 1);

            if (agent.getStatus() == DeliveryStatus.ASSIGNED
                    && agent.getCurrentLoad() < agent.getMaxCapacity()) {
                agent.setStatus(DeliveryStatus.AVAILABLE);
            }
        }

        assignment.setStatus(newStatus);

        assignmentRepository.save(assignment);

        return newStatus;
    }
}

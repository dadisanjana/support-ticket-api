package com.support.ticket.service;

import com.support.ticket.dto.TicketCreateRequest;
import com.support.ticket.dto.TicketResponse;
import com.support.ticket.dto.TicketStatusUpdateRequest;
import com.support.ticket.enums.TicketStatus;
import com.support.ticket.exception.ResourceNotFoundException;
import com.support.ticket.model.Ticket;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TicketService {

    private final Map<Long, Ticket> ticketStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public TicketResponse createTicket(TicketCreateRequest request) {
        Long ticketId = idGenerator.getAndIncrement();
        LocalDateTime now = LocalDateTime.now();

        Ticket ticket = new Ticket(
                ticketId,
                request.getCustomerName(),
                request.getCustomerEmail(),
                request.getCategory(),
                request.getSubject(),
                request.getDescription(),
                request.getPriority(),
                TicketStatus.OPEN,
                now,
                now
        );

        ticketStore.put(ticketId, ticket);

        return mapToResponse(ticket);
    }

    public List<TicketResponse> getAllTickets() {
        return ticketStore.values()
                .stream()
                .sorted(Comparator.comparing(Ticket::getId))
                .map(this::mapToResponse)
                .toList();
    }

    public TicketResponse getTicketById(Long id) {
        Ticket ticket = findTicketOrThrow(id);
        return mapToResponse(ticket);
    }

    public TicketResponse updateTicketStatus(Long id, TicketStatusUpdateRequest request) {
        Ticket ticket = findTicketOrThrow(id);

        ticket.setStatus(request.getStatus());
        ticket.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(ticket);
    }

    public void deleteTicket(Long id) {
        Ticket ticket = findTicketOrThrow(id);
        ticketStore.remove(ticket.getId());
    }

    private Ticket findTicketOrThrow(Long id) {
        Ticket ticket = ticketStore.get(id);

        if (ticket == null) {
            throw new ResourceNotFoundException("Ticket not found with id: " + id);
        }

        return ticket;
    }

    private TicketResponse mapToResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getCustomerName(),
                ticket.getCustomerEmail(),
                ticket.getCategory(),
                ticket.getSubject(),
                ticket.getDescription(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}
package com.example.support;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PatchMapping;

@RestController
public class TicketController {

    private final TicketRepository repository = new TicketRepository();
    private final TicketService ticketService = new TicketService();
    private final AtomicInteger nextTicketId = new AtomicInteger(103);

    public TicketController() {
        repository.save(new Ticket(101, "I can't download my account statement"));
        repository.save(new Ticket(102, "I need help signing in"));
    }

    @GetMapping("/tickets/{id}")
    public Ticket getTicket(@PathVariable("id") int id) {
        try {
            return repository.findById(id);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage());
        }
    }
    public record CreateTicketRequest(String subject) {
    }

    @PostMapping("/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket createTicket(@RequestBody CreateTicketRequest request) {
        if (request.subject() == null || request.subject().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Enter a ticket subject"
            );
        }

        int id = nextTicketId.getAndIncrement();
        Ticket ticket = new Ticket(id, request.subject().trim());
        repository.save(ticket);

        return ticket;
    }
    public record UpdateTicketStatusRequest(TicketStatus status) {
    }

    @PatchMapping("/tickets/{id}/status")
    public Ticket updateTicketStatus(
            @PathVariable("id") int id,
            @RequestBody UpdateTicketStatusRequest request
    ) {
        if (request.status() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Enter a ticket status"
            );
        }

        Ticket ticket = getTicket(id);

        synchronized (ticket) {
            try {
                ticketService.updateStatus(ticket, request.status());
            } catch (IllegalArgumentException exception) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, exception.getMessage()
                );
            }
        }

        return ticket;
    }
}
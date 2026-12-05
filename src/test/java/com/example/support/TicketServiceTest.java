package com.example.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketServiceTest {

    @Test
    void openTicketCanMoveToInProgress() {
        TicketService ticketService = new TicketService();

        TicketStatus actualStatus = ticketService.changeStatus(
                TicketStatus.OPEN, TicketStatus.IN_PROGRESS
        );

        assertEquals(TicketStatus.IN_PROGRESS, actualStatus);
    }
    @Test
    void openTicketCannotSkipToResolved() {
        TicketService ticketService = new TicketService();

        assertThrows(IllegalArgumentException.class, () -> {
            ticketService.changeStatus(TicketStatus.OPEN, TicketStatus.RESOLVED);
        });
    }
    @Test
    void allowedUpdateChangesTheTicketStatus() {
        TicketService service = new TicketService();
        Ticket ticket = new Ticket(101, "I need help signing in");

        service.updateStatus(ticket, TicketStatus.IN_PROGRESS);

        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
    }

    @Test
    void rejectedUpdateLeavesTheTicketOpen() {
        TicketService service = new TicketService();
        Ticket ticket = new Ticket(102, "I can't download my account statement");

        assertThrows(IllegalArgumentException.class, () ->
                service.updateStatus(ticket, TicketStatus.RESOLVED)
        );

        assertEquals(TicketStatus.OPEN, ticket.getStatus());
    }
}
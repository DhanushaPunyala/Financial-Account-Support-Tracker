package com.example.support;

public class TicketService {

    public TicketStatus changeStatus(TicketStatus current, TicketStatus requested) {
        if (current == TicketStatus.OPEN && requested == TicketStatus.IN_PROGRESS) {
            return requested;
        }

        if (current == TicketStatus.IN_PROGRESS && requested == TicketStatus.RESOLVED) {
            return requested;
        }

        throw new IllegalArgumentException(
                "Cannot change status from " + current + " to " + requested
        );
    }
    public void updateStatus(Ticket ticket, TicketStatus requestedStatus) {
        TicketStatus approvedStatus = changeStatus(ticket.getStatus(), requestedStatus);
        ticket.setStatus(approvedStatus);
    }
}
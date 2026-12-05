package com.example.support;

public class Main {

    public static void main(String[] args) {
        TicketRepository repository = new TicketRepository();
        TicketService ticketService = new TicketService();

        repository.save(new Ticket(101, "I can't download my account statement"));
        repository.save(new Ticket(102, "I need help signing in"));

        Ticket ticket = repository.findById(102);

        System.out.println("Found ticket " + ticket.getId());
        System.out.println("Problem: " + ticket.getSubject());
        System.out.println("Starting status: " + ticket.getStatus());

        ticketService.updateStatus(ticket, TicketStatus.IN_PROGRESS);

        System.out.println("Updated status: " + ticket.getStatus());
    }
}
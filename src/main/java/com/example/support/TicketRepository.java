package com.example.support;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class TicketRepository {

    private final Map<Integer, Ticket> tickets = new ConcurrentHashMap<>();

    public void save(Ticket ticket) {
        tickets.put(ticket.getId(), ticket);
    }

    public Ticket findById(int id) {
        Ticket ticket = tickets.get(id);

        if (ticket == null) {
            throw new IllegalArgumentException("Ticket " + id + " was not found");
        }

        return ticket;
    }
}
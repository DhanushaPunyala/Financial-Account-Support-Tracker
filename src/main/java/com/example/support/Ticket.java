package com.example.support;

public class Ticket {

    private final int id;
    private final String subject;
    private volatile TicketStatus status;

    public Ticket(int id, String subject) {
        this.id = id;
        this.subject = subject;
        this.status = TicketStatus.OPEN;
    }

    public int getId() {
        return id;
    }

    public String getSubject() {
        return subject;
    }

    public TicketStatus getStatus() {
        return status;
    }

    void setStatus(TicketStatus status) {
        this.status = status;
    }
}
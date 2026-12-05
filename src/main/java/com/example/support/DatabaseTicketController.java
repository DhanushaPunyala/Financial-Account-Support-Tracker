package com.example.support;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
public class DatabaseTicketController {
    private static final RowMapper<Ticket> TICKET_ROW_MAPPER = (row, rowNumber) -> {
        Ticket ticket = new Ticket(row.getInt("id"), row.getString("subject"));
        ticket.setStatus(TicketStatus.valueOf(row.getString("status")));
        return ticket;
    };
    private final JdbcTemplate jdbc;
    private final TicketService ticketService = new TicketService();

    public DatabaseTicketController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record CreateTicketRequest(String subject) {
    }

    @PostMapping("/db/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket createTicket(@RequestBody CreateTicketRequest request) {
        String subject = request.subject();

        if (subject == null || subject.isBlank() || subject.strip().length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Enter a subject of 1 to 255 characters"
            );
        }

        Integer id = jdbc.queryForObject(
                "INSERT INTO public.tickets (subject) VALUES (?) RETURNING id",
                Integer.class,
                subject.strip()
        );

        return getTicket(id);
    }

    @GetMapping("/db/tickets/{id}")
    public Ticket getTicket(@PathVariable("id") int id) {
        return jdbc.query(
                "SELECT id, subject, status FROM public.tickets WHERE id = ?",
                TICKET_ROW_MAPPER,
                id
        ).stream().findFirst().orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket was not found")
        );
    }
    public record UpdateTicketStatusRequest(TicketStatus status) {
    }
    @Transactional
    @PatchMapping("/db/tickets/{id}/status")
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
        TicketStatus previousStatus = ticket.getStatus();

        try {
            ticketService.updateStatus(ticket, request.status());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, exception.getMessage()
            );
        }

        int rowsUpdated = jdbc.update(
                "UPDATE public.tickets SET status = ? WHERE id = ? AND status = ?",
                ticket.getStatus().name(),
                id,
                previousStatus.name()
        );

        if (rowsUpdated == 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ticket changed. Read it again before retrying."
            );
        }
        jdbc.update(
                """
                INSERT INTO public.ticket_status_history
                    (ticket_id, previous_status, new_status)
                VALUES (?, ?, ?)
                """,
                id,
                previousStatus.name(),
                ticket.getStatus().name()
        );

        return ticket;
    }
    public record TicketStatusHistoryEntry(
            String previousStatus,
            String newStatus,
            OffsetDateTime changedAt
    ) {
    }

    @GetMapping("/db/tickets/{id}/history")
    public List<TicketStatusHistoryEntry> getTicketHistory(
            @PathVariable("id") int id
    ) {
        getTicket(id);

        return jdbc.query(
                """
                SELECT previous_status, new_status, changed_at
                FROM public.ticket_status_history
                WHERE ticket_id = ?
                ORDER BY id
                """,
                (row, rowNumber) -> new TicketStatusHistoryEntry(
                        row.getString("previous_status"),
                        row.getString("new_status"),
                        row.getObject("changed_at", OffsetDateTime.class)
                ),
                id
        );
    }
    @GetMapping("/db/tickets")
    public List<Ticket> listTickets(
            @RequestParam(name = "status", required = false) TicketStatus status,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        if (page < 1 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be at least 1 and size must be between 1 and 100"
            );
        }

        long offset = (page - 1L) * size;

        if (status == null) {
            return jdbc.query(
                    """
                    SELECT id, subject, status
                    FROM public.tickets
                    ORDER BY id DESC
                    LIMIT ? OFFSET ?
                    """,
                    TICKET_ROW_MAPPER,
                    size,
                    offset
            );
        }

        return jdbc.query(
                """
                SELECT id, subject, status
                FROM public.tickets
                WHERE status = ?
                ORDER BY id DESC
                LIMIT ? OFFSET ?
                """,
                TICKET_ROW_MAPPER,
                status.name(),
                size,
                offset
        );
    }
}
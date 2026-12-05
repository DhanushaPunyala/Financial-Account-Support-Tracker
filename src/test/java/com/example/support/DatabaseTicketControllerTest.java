package com.example.support;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class DatabaseTicketControllerTest {

    @Test
    void blankSubjectIsRejectedBeforeCallingTheDatabase() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        DatabaseTicketController controller = new DatabaseTicketController(jdbc);

        var request = new DatabaseTicketController.CreateTicketRequest("   ");

        var error = assertThrows(
                ResponseStatusException.class,
                () -> controller.createTicket(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(jdbc);
    }
    @Test
    void pageZeroReturnsBadRequest() throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        DatabaseTicketController controller = new DatabaseTicketController(jdbc);
        MockMvc mockMvc = standaloneSetup(controller).build();

        mockMvc.perform(get("/db/tickets").param("page", "0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(jdbc);
    }
}
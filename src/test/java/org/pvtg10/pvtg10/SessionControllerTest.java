package org.pvtg10.pvtg10;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.pvtg10.pvtg10.Controllers.SessionController;
import org.pvtg10.pvtg10.Models.Session;
import org.pvtg10.pvtg10.Services.SessionService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class SessionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private SessionService sessionService;

    @InjectMocks
    private SessionController sessionController;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(sessionController).build();
    }

    @Test
    public void testAddSession() throws Exception {
        doNothing().when(sessionService).addSession(anyLong(), any(LocalDate.class), any(LocalTime.class));

        mockMvc.perform(post("/old/session/add")
                .param("company_id", "1")
                .param("date", "2023-05-26")
                .param("time", "10:00"))
                .andExpect(status().isOk())
                .andExpect(content().string("Session Added"));

        verify(sessionService).addSession(1L, LocalDate.parse("2023-05-26"), LocalTime.parse("10:00"));
    }

    @Test
    public void testGetAllSessions() throws Exception {
        List<Session> sessions = new ArrayList<>();
        sessions.add(new Session()); // Add sample sessions as needed
        when(sessionService.getSessionByCompany(anyLong())).thenReturn(sessions);

        mockMvc.perform(get("/old/session/1"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]")); // Adjust the expected JSON content as needed

        verify(sessionService).getSessionByCompany(1L);
    }
}
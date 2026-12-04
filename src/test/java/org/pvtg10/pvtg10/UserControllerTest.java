package org.pvtg10.pvtg10;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.pvtg10.pvtg10.Controllers.UserController;
import org.pvtg10.pvtg10.Models.User;
import org.pvtg10.pvtg10.Services.UserService;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }

    @Test
    public void testAddUser() throws Exception {
        doNothing().when(userService).addUser(any(String.class), any(String.class), any(Boolean.class));

        mockMvc.perform(post("/user/add")
                .param("username", "testuser")
                .param("password", "password")
                .param("isAdmin", "true"))
                .andExpect(status().isOk());

        verify(userService).addUser("testuser", "password", true);
    }

    @Test
    public void testChangeUsername() throws Exception {
        doNothing().when(userService).changeUsername(any(Long.class), any(String.class), any(User.class));

        User currentUser = new User();
        currentUser.setUsername("currentUsername");

        mockMvc.perform(put("/user/1/username")
                .param("newUsername", "newUsername")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"currentUsername\"}"))
                .andExpect(status().isOk());

        verify(userService).changeUsername(1L, "newUsername", currentUser);
    }

    @Test
    public void testChangePassword() throws Exception {
        doNothing().when(userService).changePassword(any(Long.class), any(String.class), any(User.class), any(String.class));

        User currentUser = new User();
        currentUser.setPassword("currentPassword");

        mockMvc.perform(put("/user/1/password")
                .param("newPassword", "newPassword")
                .param("currentPassword", "currentPassword")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\": \"currentPassword\"}"))
                .andExpect(status().isOk());

        verify(userService).changePassword(1L, "newPassword", currentUser, "currentPassword");
    }
}
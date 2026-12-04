package org.pvtg10.pvtg10;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.pvtg10.pvtg10.Models.Company;
import org.pvtg10.pvtg10.Models.Session;
import org.pvtg10.pvtg10.Models.User;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import java.util.HashSet;

class UserTest {
    private User user;
    
    @Test
    void testUsername() {
        User user = new User();
        user.setUsername("testuser");
        assertNotNull(user.getUsername(), "The Username should not be null");
        assertEquals("testuser", user.getUsername());
        
    }
    @Test
    void testPassword() {
        User user = new User();
        user.setPassword("password123");
        assertNotNull(user.getPassword(), "The Password should not be null");

        assertEquals("password123", user.getPassword());
    }
    @Test
    void testId() {
        User user = new User();
        user.setId(1L);
        assertNotNull(user.getId(), "The ID should not be null");
        assertEquals(1L, user.getId());
        
    }
    @Test
    void testAdminRights(){
        User user = new User(true);
        assertTrue(user.getAdminRights());
        assertEquals(true, user.getAdminRights());
    }




}
package org.pvtg10.pvtg10.Services;

import org.pvtg10.pvtg10.Models.User;
import org.springframework.stereotype.Service;

@Service
public class LoggingService {

    public void logChangeUsername(User admin, User user) {
        System.out.println("User " + admin.getUsername() + " changed username of user " + user.getUsername());
    }

    public void logChangePassword(User admin, User user) {
        System.out.println("User " + admin.getUsername() + " changed password of user " + user.getUsername());
    }
}
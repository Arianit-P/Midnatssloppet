package org.pvtg10.pvtg10.Controllers;


import org.pvtg10.pvtg10.Models.User;

import org.pvtg10.pvtg10.Services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    UserService userService;

    @PostMapping("/add")
    private @ResponseBody String addUser(@RequestParam(name = "username") String username, @RequestParam(name = "password" )String password, @RequestParam(name = "isAdmin")boolean isAdmin){
        userService.addUser(username, password, isAdmin);
        return "user added";
    }

    @PutMapping("/{userId}/username")
    public void changeUsername(@PathVariable Long userId, @RequestParam String newUsername, @RequestBody User currentUser) {
        userService.changeUsername(userId, newUsername, currentUser);
    }

    @PutMapping("/{userId}/password")
    public void changePassword(@PathVariable Long userId, @RequestParam String newPassword, @RequestBody User currentUser, @RequestParam String currentPassword) {
        userService.changePassword(userId, newPassword, currentUser, currentPassword);
    }
}


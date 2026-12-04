package org.pvtg10.pvtg10.Controllers;

import org.pvtg10.pvtg10.Services.AttendanceService;
import org.pvtg10.pvtg10.Models.Attendance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService service;

    @PostMapping("/add")
    public Attendance registerAttendance(@RequestParam(name = "user_id") Long userID, @RequestParam(name = "session_id") Long sessionID) {
        return service.registerAttendance(userID, sessionID);
    }
}
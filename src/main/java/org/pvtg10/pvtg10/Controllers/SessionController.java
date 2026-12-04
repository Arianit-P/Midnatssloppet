package org.pvtg10.pvtg10.Controllers;

import org.pvtg10.pvtg10.Models.Session;
import org.pvtg10.pvtg10.Services.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


@RestController
@RequestMapping(value = "/old/session")
public class SessionController {

    @Autowired
    private SessionService sessionService;

    @PostMapping(value = "/add")
    public String addSession(@RequestParam(name = "company_id")Long company_id, @RequestParam(name = "date") String date, @RequestParam(name="time") String time){
        sessionService.addSession(company_id, LocalDate.parse(date), LocalTime.parse(time));

        return "Session Added";
    }

    @GetMapping(value = "/{company_id}")
    public List<Session> getAllSessions(@PathVariable long company_id){
        return sessionService.getSessionByCompany(company_id);
    }
}

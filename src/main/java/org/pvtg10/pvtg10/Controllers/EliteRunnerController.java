package org.pvtg10.pvtg10.Controllers;

import org.pvtg10.pvtg10.Models.EliteRunner;
import org.pvtg10.pvtg10.Services.EliteRunnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class EliteRunnerController {

    @Autowired
    private EliteRunnerService eliteRunnerService;
    //private ArrayList<EliteRunner> eliteRunnerList = new ArrayList<>();
    
    @GetMapping("/elite-runners")
    public List<EliteRunner> getAllEliteRunners() {
        return eliteRunnerService.getAllEliteRunners();
    }
}

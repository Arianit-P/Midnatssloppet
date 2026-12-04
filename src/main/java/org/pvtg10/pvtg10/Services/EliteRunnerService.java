package org.pvtg10.pvtg10.Services;

import org.pvtg10.pvtg10.Models.EliteRunner;
import org.pvtg10.pvtg10.Repositorys.EliteRunnerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EliteRunnerService {

    @Autowired
    private EliteRunnerRepository eliteRunnerRepository;

    public List<EliteRunner> getAllEliteRunners() {
        return eliteRunnerRepository.findAll();
    }
}
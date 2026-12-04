package org.pvtg10.pvtg10.Services;

import jakarta.transaction.Transactional;
import org.pvtg10.pvtg10.Models.Company;
import org.pvtg10.pvtg10.Models.Session;
import org.pvtg10.pvtg10.Repositorys.CompanyRepository;
import org.pvtg10.pvtg10.Repositorys.SessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


@Service
public class SessionService {

    final private SessionRepository sessionRepository;
    final private CompanyRepository companyRepository;

    @Autowired
    public SessionService(SessionRepository sessionRepository, CompanyRepository companyRepository){
        this.sessionRepository = sessionRepository;
        this.companyRepository = companyRepository;
    }

    @Transactional
    public Session addSession(Long companyID, LocalDate date, LocalTime time){
        Company company = companyRepository.findById(companyID).orElseThrow(() -> new RuntimeException("Company not found"));
        if (company == null) {
            throw new IllegalStateException("Company is null, cannot create session.");
        }

        Session session = new Session(company);
        session.setTime(time);
        session.setDate(date);

        return sessionRepository.save(session);
    }
    public List<Session> getSessionByDate(LocalDate date){
        return sessionRepository.findByDate(date);
    }

    public List<Session> getSessionByCompany(Long companyID){
        return sessionRepository.findBycompany_id(companyID);
    }

    public List<Session> getAllSessions(){
        Iterable<Session> sessions = sessionRepository.findAll();
        List<Session> sessionList = new ArrayList<>();
        sessions.forEach(sessionList::add);
        return sessionList;
    }
}

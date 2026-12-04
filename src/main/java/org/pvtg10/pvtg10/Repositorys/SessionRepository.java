package org.pvtg10.pvtg10.Repositorys;

import org.pvtg10.pvtg10.Models.Session;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;

public interface SessionRepository extends CrudRepository<Session, Long> {

    List<Session> findByDate(LocalDate date);

    List<Session> findAll();

    List<Session> findBycompany_id(Long company_id);
}

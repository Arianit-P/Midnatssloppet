package org.pvtg10.pvtg10.Repositorys;

import org.pvtg10.pvtg10.Models.Attendance;
import org.pvtg10.pvtg10.Models.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;


public interface AttendanceRepository extends CrudRepository<Attendance,Long> {

    public List<User> findAllBySession_Id(Long session_id);
}

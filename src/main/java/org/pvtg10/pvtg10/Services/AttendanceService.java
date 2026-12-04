package org.pvtg10.pvtg10.Services;
import org.pvtg10.pvtg10.Models.Attendance;
import org.pvtg10.pvtg10.Models.Session;
import org.pvtg10.pvtg10.Models.User;
import org.pvtg10.pvtg10.Repositorys.AttendanceRepository;
import org.pvtg10.pvtg10.Repositorys.SessionRepository;
import org.pvtg10.pvtg10.Repositorys.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;

    @Autowired
    public AttendanceService(AttendanceRepository attendanceRepository, SessionRepository sessionRepository, UserRepository userRepository){
        this.attendanceRepository = attendanceRepository;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    public Attendance registerAttendance(Long userId, Long sessionID) {
        Session session = sessionRepository.findById(sessionID).orElseThrow(() -> new RuntimeException("Session not found"));
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        Attendance attendance = new Attendance(user,session);
        attendanceRepository.save(attendance);

        return attendance;
    }
}

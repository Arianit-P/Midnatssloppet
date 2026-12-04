package org.pvtg10.pvtg10.Models;

import jakarta.persistence.*;

@Entity
@Table(name = "attendance")
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;


    @ManyToOne(optional = false)
    @JoinColumn(name = "session_id",nullable = false)
    private Session session;

    @ManyToOne(optional = false)
    @JoinColumn(name ="user_id",nullable = false)
    private User user;

    public Attendance(User user, Session session) {
        this.user = user;
        this.session = session;
    }

    public Attendance() {

    }

    // Standard getters och setters
    public Long getId() {
        return id;
    }
}
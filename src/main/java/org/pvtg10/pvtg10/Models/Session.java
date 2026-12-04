package org.pvtg10.pvtg10.Models;


import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Entity
@Table(name="sessions")
public class Session {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private LocalDate date;
    private LocalTime time;
    private String sessionMessage;
    private String sessionSegment;
    private String sessionWorkout;
    private double startLat;
    private double startLon;

    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id",nullable = false)
    @JsonBackReference
    private Company company;


    @ManyToMany(mappedBy = "sessions")
    private Set<User> users;

    public Session(Company company){

        this.company = company;
    }

    public Session() {

    }

    public void setId(Long id) {

        this.id = id;
    }

    public Long getId() {

        return id;
    }

    public void setCompany(Company company) {

        this.company = company;
    }

    public Set<User> getUsers(){

        return users;
    }

    public LocalTime getTime(){

        return time;
    }
    public void setTime(LocalTime time){

        this.time = time;
    }


    public void setDate(LocalDate date){

        this.date = date;
    }

    public LocalDate getDate(){

        return date;
    }

    public Company getCompany() {

        return company;
    }

    public void setSessionMessage(String sessionMessage) {
        this.sessionMessage = sessionMessage;
    }

    public void setSessionSegment(String sessionSegment) {
        this.sessionSegment = sessionSegment;
    }

    public void setSessionWorkout(String sessionWorkout) {
        this.sessionWorkout = sessionWorkout;
    }

    public void setStartLat(double startLat) {
        this.startLat = startLat;
    }

    public void setStartLon(double startLon) {
        this.startLon = startLon;
    }

    @Override
    public String toString() {
        return "MyClass{" +
                "id=" + id +
                ", date=" + date +
                ", time=" + time +
                ", sessionMessage='" + sessionMessage + '\'' +
                ", sessionSegment='" + sessionSegment + '\'' +
                ", sessionWorkout='" + sessionWorkout + '\'' +
                ", startLat=" + startLat +
                ", startLon=" + startLon +
                '}';
    }
}

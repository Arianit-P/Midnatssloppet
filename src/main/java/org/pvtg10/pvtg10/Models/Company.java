package org.pvtg10.pvtg10.Models;


import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "companies")
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id ;
    private String name;

    private float longitude;
    private float latitude;
    private double distance;

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Session> sessions;

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL)
    private List<User> users;


    private String registrationCode;

    public List<Session> getSessions() {
        return sessions;
    }

    public Long getId() {
        return id;
    }

    public void setSessions(ArrayList<Session> sessions) {
        this.sessions = sessions;
    }

    public String getName(){
        return this.name;
    }
    public void setName(String name){
        this.name = name;
    }

    public void setLocation(float longitude, float latitude){
        this.longitude = longitude;
        this.latitude = latitude;
    }

    public void setLongitude(float longitude){
        this.longitude = longitude;
    }
    public float getLongitude(){
        return this.longitude;
    }
    public void setLatitude(float latitude){
        this.latitude = latitude;
    }
    public float getLatitude(){
        return this.latitude;
    }
    public void setDistance(double distance){
        this.distance = distance;
    }
    public double getDistance(){
        return this.distance;
    }

    public void setRegistrationCode(String registrationCode) {
        this.registrationCode = registrationCode;
    }

    public String getRegistrationCode() {
        return registrationCode;
    }
}

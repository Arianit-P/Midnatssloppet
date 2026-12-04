package org.pvtg10.pvtg10.Models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {

    private boolean isAdmin;
    
    private String username;

    @JsonIgnore
    private String password;
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToMany
    @JoinTable(
            name = "attendance",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "session_id")
    )
    private Set<Session> sessions;



    public User() {}

        public User(boolean admin) {
            this.isAdmin = admin;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setId(Long newId){
        this.id = newId;
    }

    public Long getId(){
        return this.id;
    }
    /*
    public void setAdminRights(boolean rights){
        this.isAdmin = rights;
    }
     */
    public boolean getAdminRights(){
        return isAdmin;
    }
}
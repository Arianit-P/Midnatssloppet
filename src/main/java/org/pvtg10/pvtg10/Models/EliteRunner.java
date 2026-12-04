package org.pvtg10.pvtg10.Models;


import jakarta.persistence.*;

@Entity
public class EliteRunner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int age;
    private String characteristic; // Exempel: Marathon, Sprint, Långdistans etc.
    private String achievement; // Exempel: Tidigare mästerskap, priser osv.

    public void setId(Long id){
        this.id = id;
    }

    public Long getId(){
        return this.id;
    }

    public void setName(String name){
        this.name = name;
    }

    public String getName(){
        return name;
    }

    public void setAge(int age){
        this.age = age;
    }

    public int getAge(){
        return age;
    }
    
    public void setCharacteristic(String ch){
        this.characteristic = ch;
    }
    
    public String getCharacteristic(){
        return this.characteristic;
    }

    public void setAchievement(String ach){
        this.achievement = ach;
    }

    public String getAchievement(){
        return this.achievement;
    } 

}



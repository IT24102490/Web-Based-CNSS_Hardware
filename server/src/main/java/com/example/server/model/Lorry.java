package com.example.server.model;
import jakarta.persistence.*;
@Entity @Table(name = "lorries")
public class Lorry {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(nullable=false, unique=true) private String registrationNo;
 @Column(nullable=false) private String lorryType;
 @Column(nullable=false) private String availabilityStatus;
 @Column(nullable=false) private String branch;
 public Long getId(){return id;} public void setId(Long v){id=v;} public String getRegistrationNo(){return registrationNo;} public void setRegistrationNo(String v){registrationNo=v;} public String getLorryType(){return lorryType;} public void setLorryType(String v){lorryType=v;} public String getAvailabilityStatus(){return availabilityStatus;} public void setAvailabilityStatus(String v){availabilityStatus=v;} public String getBranch(){return branch;} public void setBranch(String v){branch=v;}
}

package com.example.server.model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity @Table(name = "installation_teams")
public class InstallationTeam {
    
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String teamName;
 @Column(nullable=false) private String teamLeader;
 private String contactNo;
 @Column(nullable=false) private String availabilityStatus;
 @Column(nullable=false) private String branch;
 public Long getId(){return id;} public void setId(Long v){id=v;} public String getTeamName(){return teamName;} public void setTeamName(String v){teamName=v;} public String getTeamLeader(){return teamLeader;} public void setTeamLeader(String v){teamLeader=v;} public String getContactNo(){return contactNo;} public void setContactNo(String v){contactNo=v;} public String getAvailabilityStatus(){return availabilityStatus;} public void setAvailabilityStatus(String v){availabilityStatus=v;} public String getBranch(){return branch;} public void setBranch(String v){branch=v;}
}

package com.example.server.model;
import jakarta.persistence.*;
@Entity @Table(name = "installations")
public class Installation {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(nullable=false, unique=true) private Long deliveryId;
 @Column(nullable=false) private Long teamId;
 @Column(nullable=false) private String installationDate;
 @Column(nullable=false) private Integer progress;
 @Column(nullable=false) private String completionStatus;
 @Column(nullable=false) private String customerConfirmation;
 @Column(nullable=false) private String branch;
 public Long getId(){return id;} public void setId(Long v){id=v;} public Long getDeliveryId(){return deliveryId;} public void setDeliveryId(Long v){deliveryId=v;} public Long getTeamId(){return teamId;} public void setTeamId(Long v){teamId=v;} public String getInstallationDate(){return installationDate;} public void setInstallationDate(String v){installationDate=v;} public Integer getProgress(){return progress;} public void setProgress(Integer v){progress=v;} public String getCompletionStatus(){return completionStatus;} public void setCompletionStatus(String v){completionStatus=v;} public String getCustomerConfirmation(){return customerConfirmation;} public void setCustomerConfirmation(String v){customerConfirmation=v;} public String getBranch(){return branch;} public void setBranch(String v){branch=v;}
}

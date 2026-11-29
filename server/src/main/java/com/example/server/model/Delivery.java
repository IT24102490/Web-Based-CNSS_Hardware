package com.example.server.model;
import jakarta.persistence.*;
@Entity @Table(name = "deliveries")
public class Delivery {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long orderId;
 @Column(nullable=false) private String deliveryDate;
 private String timeSlot;
 @Column(nullable=false) private String deliveryLocation;
 @Column(nullable=false) private Long lorryId;
 @Column(nullable=false) private String status;
 private String notes;
 private String failureReason;
 @Column(nullable=false) private String branch;
 public Long getId(){return id;} public void setId(Long v){id=v;} public Long getOrderId(){return orderId;} public void setOrderId(Long v){orderId=v;} public String getDeliveryDate(){return deliveryDate;} public void setDeliveryDate(String v){deliveryDate=v;} public String getDeliveryLocation(){return deliveryLocation;} public void setDeliveryLocation(String v){deliveryLocation=v;} public Long getLorryId(){return lorryId;} public void setLorryId(Long v){lorryId=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public String getBranch(){return branch;} public void setBranch(String v){branch=v;}
 public String getTimeSlot(){return timeSlot;} public void setTimeSlot(String v){timeSlot=v;} public String getNotes(){return notes;} public void setNotes(String v){notes=v;} public String getFailureReason(){return failureReason;} public void setFailureReason(String v){failureReason=v;}
}

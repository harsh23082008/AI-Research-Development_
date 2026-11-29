package com.airesearch.model;

import java.io.Serializable;

public class User implements Serializable {
    private long id;
    private String fullName, email, role, status;
    public User() { }
    public User(long id, String fullName, String email, String role, String status) {
        this.id=id; this.fullName=fullName; this.email=email; this.role=role; this.status=status;
    }
    public long getId(){return id;} public void setId(long id){this.id=id;}
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getRole(){return role;} public void setRole(String v){role=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
}

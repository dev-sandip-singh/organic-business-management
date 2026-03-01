package com.business.entities;

import java.util.List;
import jakarta.persistence.*;

// @Entity annotation batata hai ki yeh class JPA entity hai
// Iska matlab yeh class database table se map hogi
@Entity
public class User {
    
    // ========== PRIMARY KEY ==========
    // @Id annotation batata hai ki yeh field primary key hai
    @Id
    // @GeneratedValue automatically generate karta hai primary key ki value
    // GenerationType.IDENTITY means database ka auto-increment feature use hoga
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // uId - User ki unique identifier (Long type use kiya gaya hai)
    private Long uId;
    
    // ========== BASIC USER INFO ==========
    // uname - User ka naam
    private String uname;
    
    // uemail - User ka email address (login ke liye use hoga)
    private String uemail;
    
    // upassword - User ka password (login authentication ke liye)
    private String upassword;
    
    // unumber - User ka phone number (optional)
    private String unumber;
    
    // 🔥 ADD THIS FIELD - User profile image
    // @Column specifies column details
    // name = "image_path" - database column name
    // length = 500 - VARCHAR(500) in database
    @Column(name = "image_path", length = 500)
    // imagePath - User profile image ka file path ya URL
    private String imagePath;
    
    // ========== ONE-TO-MANY RELATIONSHIP WITH ORDERS ==========
    // @OneToMany means ek user ke multiple orders ho sakte hain
    // mappedBy = "user" - Orders entity mein "user" field se map karo
    // cascade = CascadeType.ALL - User operations cascade honge orders par bhi
    //   Agar user delete hoga to uske saare orders bhi delete honge
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    // orders - User ke saare orders ki list
    private List<Orders> orders;
    
    // ========== CONSTRUCTORS ==========
    // Default constructor - JPA ke liye required hai
    public User() {}
    
    // Parameterized constructor - easy object creation ke liye
    public User(String uname, String uemail, String upassword) {
        this.uname = uname;
        this.uemail = uemail;
        this.upassword = upassword;
    }
    
    // ========== GETTERS AND SETTERS ==========
    // Saare fields ke liye getter aur setter methods
    
    public Long getUId() {
        return uId;
    }
    
    public void setUId(Long uId) {
        this.uId = uId;
    }
    
    public String getUname() {
        return uname;
    }
    
    public void setUname(String uname) {
        this.uname = uname;
    }
    
    public String getUemail() {
        return uemail;
    }
    
    public void setUemail(String uemail) {
        this.uemail = uemail;
    }
    
    public String getUpassword() {
        return upassword;
    }
    
    public void setUpassword(String upassword) {
        this.upassword = upassword;
    }
    
    public String getUnumber() {
        return unumber;
    }
    
    public void setUnumber(String unumber) {
        this.unumber = unumber;
    }
    
    // 🔥 ADD THIS GETTER/SETTER
    public String getImagePath() {
        return imagePath;
    }
    
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
    
    public List<Orders> getOrders() {
        return orders;
    }
    
    public void setOrders(List<Orders> orders) {
        this.orders = orders;
    }
    
    // ========== TO STRING METHOD ==========
    // Object ko string representation mein convert karne ke liye
    // Debugging ke liye useful hai - password include nahi kiya security ke liye
    @Override
    public String toString() {
        return "User [uId=" + uId + ", uname=" + uname + ", uemail=" + uemail + "]";
    }
}
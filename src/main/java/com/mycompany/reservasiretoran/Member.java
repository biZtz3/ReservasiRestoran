package com.mycompany.reservasiretoran;

import java.io.Serializable;

public class Member implements Serializable { //implements Serializable agar objek member bisa disimpan ke file
    private static final long serialVersionUID =1L;
    
    private String idMember;
    private String nama;
    
    public Member(String idMember, String nama) {
        this.idMember = idMember;
        this.nama = nama;
    }
    
    public String getIdMember() { return idMember; }
    public String getNama() {return nama; }
}

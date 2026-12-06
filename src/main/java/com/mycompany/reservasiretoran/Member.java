package com.mycompany.reservasiretoran;

import java.io.Serializable;

// Entitas pendukung yang MANDIRI untuk Aggregation
// WAJIB implements Serializable agar objek Member bisa disimpan ke file
public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idMember;
    private String nama;
    private String email;   // MODUL 14: dipakai untuk validasi format email (Regex)

    public Member(String idMember, String nama) {
        this.idMember = idMember;
        this.nama = nama;
    }

    // MODUL 14: constructor tambahan dengan email (constructor lama tetap ada)
    public Member(String idMember, String nama, String email) {
        this.idMember = idMember;
        this.nama = nama;
        this.email = email;
    }

    public String getIdMember() { return idMember; }
    public String getNama() { return nama; }
    public String getEmail() {
        if (email == null) {
            return "-";
        }
        return email;
    }
}
package com.mycompany.reservasiretoran;

import java.io.Serializable;
import java.time.LocalDate;

// Class diubah menjadi abstract class
// WAJIB implements Serializable agar objek bisa disimpan ke file.
// Semua subclass (Meja, Acara, VIP) otomatis ikut mewarisi kemampuan ini.
public abstract class Reservasi implements Serializable {
    private static final long serialVersionUID = 1L;

    private String kodeReservasi;
    private String namaPelanggan;
    private int jumlahOrang;
    private int jam;

    // MODUL 14: atribut tambahan yang diisi dari Form Input GUI
    private LocalDate tanggalReservasi;
    private String catatan = "";
    private boolean preOrderMenu;

    private static int totalReservasi = 0;

    public Reservasi(String namaPelanggan, int jumlahOrang, int jam) {
        totalReservasi++;
        if (totalReservasi < 10) {
            this.kodeReservasi = "RSV-00" + totalReservasi;
        } else if (totalReservasi < 100) {
            this.kodeReservasi = "RSV-0" + totalReservasi;
        } else {
            this.kodeReservasi = "RSV-" + totalReservasi;
        }
        setNamaPelanggan(namaPelanggan);
        setJumlahOrang(jumlahOrang);
        setJam(jam);
    }

    public String getKodeReservasi() { return kodeReservasi; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public int getJumlahOrang() { return jumlahOrang; }
    public int getJam() { return jam; }
    public static int getTotalReservasi() { return totalReservasi; }

    // MODUL 14: getter dan setter atribut tambahan
    public LocalDate getTanggalReservasi() { return tanggalReservasi; }
    public void setTanggalReservasi(LocalDate tanggalReservasi) { this.tanggalReservasi = tanggalReservasi; }

    public String getCatatan() {
        if (catatan == null) {
            return "";
        }
        return catatan;
    }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public boolean isPreOrderMenu() { return preOrderMenu; }
    public void setPreOrderMenu(boolean preOrderMenu) { this.preOrderMenu = preOrderMenu; }

    // Variabel static tidak ikut di-serialize, jadi diatur ulang saat memuat data
    public static void setTotalReservasi(int total) { totalReservasi = total; }

    
     public void setNamaPelanggan(String namaPelanggan) {
        if (namaPelanggan == null || namaPelanggan.length() == 0) {
            this.namaPelanggan = "Tanpa Nama";
        } else {
            this.namaPelanggan = namaPelanggan;
        }
    }

    public void setJumlahOrang(int jumlahOrang) {
        if (jumlahOrang < 1) {
            this.jumlahOrang = 1;
        } else if (jumlahOrang > 30) {
            this.jumlahOrang = 30;
        } else {
            this.jumlahOrang = jumlahOrang;
        }
    }

    public void setJam(int jam) {
        if (jam < 10 || jam > 22) {
            this.jam = 10;
        } else {
            this.jam = jam;
        }
    }

    public double hitungBiaya() {
        return 0;
    }

    public double hitungBiaya(double diskonPersen) {
        double biaya = hitungBiaya();
        return biaya - (biaya * diskonPersen / 100);
    }

    public void tampilkanInfo() {
        System.out.printf("%-9s | %-15s | %2d orang | Jam %02d:00%n", kodeReservasi, namaPelanggan, jumlahOrang, jam);
    }

    // MODUL 13: mengembalikan info reservasi dalam bentuk String agar bisa ditampilkan di GUI
    public String getInfoTeks() {
        String teks = String.format("%s | %s | %d orang | Jam %02d:00", kodeReservasi, namaPelanggan, jumlahOrang, jam);
        if (tanggalReservasi != null) {
            teks = teks + " | " + tanggalReservasi;
        }
        return teks;
    }

    // MODUL 14: detail lengkap satu reservasi untuk ditampilkan di Alert
    public String getDetailTeks() {
        String pre = "Tidak";
        if (preOrderMenu) {
            pre = "Ya";
        }
        String catatanTeks = getCatatan();
        if (catatanTeks.isEmpty()) {
            catatanTeks = "-";
        }
        return getInfoTeks() + "\nPre-order menu : " + pre + "\nCatatan        : " + catatanTeks;
    }

    // ABSTRACT METHOD (tanpa isi, wajib di-override oleh semua subclass)
    public abstract void tampilkanKetentuan();
}
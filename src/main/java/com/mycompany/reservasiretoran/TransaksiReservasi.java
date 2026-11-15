package com.mycompany.reservasiretoran;

import java.io.FileWriter;
import java.io.IOException;

public class TransaksiReservasi {
    public static void prosesTransaksi(Member member, Reservasi reservasi) {
        System.out.println("\n===== STRUK TRANSAKSI RESERVASI =====");
        System.out.println("Member    : " + member.getNama() + " (" + member.getIdMember() + ")");
        System.out.println("Reservasi : " + reservasi.getKodeReservasi() + " a.n. " + reservasi.getNamaPelanggan());
        System.out.printf("Jam       : %02d:00%n", reservasi.getJam());
        System.out.printf("Biaya     : Rp%,.0f%n", reservasi.hitungBiaya());
        System.out.println("Status    : Berhasil dicatat di sistem.");
        
        reservasi.tampilkanKetentuan();
 
        if (reservasi instanceof DapatPreOrder) {
            ((DapatPreOrder) reservasi).prosesPreOrder();
        }
        System.out.println("=====================================");
        
        
        // MODUL 11: FILE I/O (WRITE), menulis riwayat transaksi ke file teks
        // Parameter 'true' pada FileWriter berarti data ditambahkan (append), bukan menimpa
        try {
            FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true);
            String log = "Member: " + member.getNama() + " (" + member.getIdMember() + ")" + " | Reservasi: " + reservasi.getKodeReservasi() + " a.n. " + reservasi.getNamaPelanggan() + "\n";
            pipaTulis.write(log);
            pipaTulis.close();
            System.out.println("-> [SYSTEM LOG] Transaksi dicatat ke file log_transaksi.txt");
            } catch (IOException e) {
                System.out.println("Peringatan: Gagal menulis log transaksi ke file. \" + e.getMessage()");
            }
    }   
}
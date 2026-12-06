package com.mycompany.reservasiretoran;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

// Class INDUK pengelola sistem
public class Restoran {
    private String namaRestoran;

    // KOMPOSISI: Restoran memiliki dan mengontrol AreaMakan
    private AreaMakan areaIndoor;
    private AreaMakan areaOutdoor;

    // AGREGASI: Restoran menampung objek Reservasi dan Member yang dibuat di luar
    private ArrayList<Reservasi> daftarReservasi;
    private HashMap<String, Member> dataMember;

    public Restoran(String namaRestoran) {
        this.namaRestoran = namaRestoran;

        // Komposisi: objek AreaMakan dibuat (new) di dalam constructor
        this.areaIndoor = new AreaMakan("Area Indoor", 60);
        this.areaOutdoor = new AreaMakan("Area Outdoor", 30);

        this.daftarReservasi = new ArrayList<>();
        this.dataMember = new HashMap<>();
    }

    public void bukaRestoran() {
        System.out.println("\n*** Menginisialisasi sistem " + this.namaRestoran + " ***");
        areaIndoor.bukaArea();
        areaOutdoor.bukaArea();
    }

    // ---------- AGREGASI: Reservasi (ArrayList) ----------
    public void tambahReservasi(Reservasi r) {
        daftarReservasi.add(r);
    }

    public void lihatSemuaReservasi() {
        if (daftarReservasi.isEmpty()) {
            System.out.println("Belum ada data reservasi.");
            return;
        }
        System.out.println("============ DAFTAR RESERVASI RESTORAN ============");
        for (int i = 0; i < daftarReservasi.size(); i++) {
            System.out.print((i + 1) + ". ");
            daftarReservasi.get(i).tampilkanInfo();
            daftarReservasi.get(i).tampilkanKetentuan();
            System.out.println("---------------------------------------------------");
        }
        System.out.println("Total reservasi dibuat: " + Reservasi.getTotalReservasi());
    }

    public void cariReservasi(String nama) throws ReservasiTidakDitemukanException {
        boolean ketemu = false;
        for (Reservasi r : daftarReservasi) {
            if (r.getNamaPelanggan().toLowerCase().contains(nama.toLowerCase())) {
                r.tampilkanInfo();
                ketemu = true;
            }
        }
        if (!ketemu) {
            throw new ReservasiTidakDitemukanException("Reservasi atas nama \"" + nama + "\" tidak ditemukan.");
        }
    }

    public void cariReservasi(int jam) throws ReservasiTidakDitemukanException {
        boolean ketemu = false;
        for (Reservasi r : daftarReservasi) {
            if (r.getJam() == jam) {
                r.tampilkanInfo();
                ketemu = true;
            }
        }
        if (!ketemu) {
            throw new ReservasiTidakDitemukanException("Tidak ada reservasi pada jam " + jam + ":00.");
        }
    }

    // ---------- AGREGASI: Member (HashMap) ----------
    public void tambahMember(Member m) {
        dataMember.put(m.getIdMember(), m);
    }

    public void cariMember(String id) {
        if (dataMember.containsKey(id)) {
            System.out.println("Ditemukan! Nama: " + dataMember.get(id).getNama());
        } else {
            System.out.println("Member dengan ID tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaMember() {
        System.out.println("Total Member Terdaftar: " + dataMember.size());
        for (Member m : dataMember.values()) {
            System.out.println("- ID: " + m.getIdMember() + " | Nama: " + m.getNama());
        }
    }

    // ---------- FITUR SERIALIZATION (MEMBEKUKAN OBJEK KE FILE) ----------
    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_restoran.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            // Seluruh ArrayList dan HashMap dibekukan sekaligus
            mesinPembeku.writeObject(this.daftarReservasi);
            mesinPembeku.writeObject(this.dataMember);

            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan (Serialization) ke data_restoran.dat");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    // ---------- FITUR DESERIALIZATION (MENGHIDUPKAN OBJEK DARI FILE) ----------
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_restoran.dat");
            if (!cekFile.exists()) {
                System.out.println("-> [SYSTEM LOG] File data belum ada (program dijalankan pertama kali).");
                return;
            }

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            // Merakit kembali byte menjadi ArrayList dan HashMap (urutannya sama seperti saat disimpan)
            this.daftarReservasi = (ArrayList<Reservasi>) mesinPembangkit.readObject();
            this.dataMember = (HashMap<String, Member>) mesinPembangkit.readObject();

            // Variabel static tidak ikut di-serialize, jadi diatur ulang agar kode RSV melanjutkan
            // Ambil nomor kode terbesar (bukan jumlah data), karena data bisa saja sudah ada yang dihapus
            int kodeTerbesar = 0;
            for (Reservasi r : this.daftarReservasi) {
                int nomorKode = Integer.parseInt(r.getKodeReservasi().substring(4));
                if (nomorKode > kodeTerbesar) {
                    kodeTerbesar = nomorKode;
                }
            }
            Reservasi.setTotalReservasi(kodeTerbesar);

            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data berhasil dimuat (Deserialization): "
                    + this.daftarReservasi.size() + " reservasi dan " + this.dataMember.size() + " member.");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    // ---------- FITUR MEMBACA FILE TEKS (READ) ----------
    public void bacaLogTransaksi() {
        System.out.println("\n--- Riwayat Log Transaksi ---");
        try {
            File fileLog = new File("log_transaksi.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log transaksi restoran.");
                return;
            }
            // Scanner "dicolokkan" ke File, bukan ke keyboard
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
    }

    // ---------- MODUL 13: METHOD HELPER UNTUK GUI ----------
    public String getNamaRestoran() { return this.namaRestoran; }
    public int getJumlahMember() { return dataMember.size(); }

    // Mengembalikan seluruh daftar reservasi sebagai String untuk ditampilkan di GUI
    public String getSemuaReservasiTeks() {
        if (daftarReservasi.isEmpty()) {
            return "Belum ada reservasi yang tersimpan.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarReservasi.size(); i++) {
            sb.append(i + 1).append(". ")
                    .append(daftarReservasi.get(i).getInfoTeks())
                    .append("\n");
        }
        return sb.toString();
    }

    // Pencarian real-time (Live Search) untuk KeyEvent di GUI
    public String cariReservasiLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaReservasiTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (Reservasi r : daftarReservasi) {
            if (r.getNamaPelanggan().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ")
                        .append(r.getInfoTeks())
                        .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada reservasi yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    // Mengembalikan seluruh data member sebagai String untuk ditampilkan di GUI
    public String getSemuaMemberTeks() {
        if (dataMember.isEmpty()) {
            return "Belum ada member terdaftar.";
        }
        StringBuilder sb = new StringBuilder();
        for (Member m : dataMember.values()) {
            sb.append("- ID: ").append(m.getIdMember())
                    .append(" | Nama: ").append(m.getNama())
                    .append(" | Email: ").append(m.getEmail())
                    .append("\n");
        }
        return sb.toString();
    }

    // ---------- MODUL 14: METHOD HELPER UNTUK FORM, HAPUS, DAN DIALOG ----------
    // Baris untuk ListView, dengan filter nama (kataKunci kosong = tampilkan semua)
    public ArrayList<String> getBarisReservasi(String kataKunci) {
        ArrayList<String> baris = new ArrayList<>();
        for (Reservasi r : daftarReservasi) {
            if (kataKunci == null || kataKunci.trim().isEmpty()
                    || r.getNamaPelanggan().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                baris.add(r.getInfoTeks());
            }
        }
        return baris;
    }

    public Reservasi cariReservasiByKode(String kode) throws ReservasiTidakDitemukanException {
        for (Reservasi r : daftarReservasi) {
            if (r.getKodeReservasi().equals(kode)) {
                return r;
            }
        }
        throw new ReservasiTidakDitemukanException("Reservasi dengan kode " + kode + " tidak ditemukan.");
    }

    public void hapusReservasi(String kode) throws ReservasiTidakDitemukanException {
        Reservasi target = cariReservasiByKode(kode);
        daftarReservasi.remove(target);
    }

    // Pilihan untuk ComboBox dan ChoiceDialog, contoh: "RSV-001 - Andi"
    public ArrayList<String> getDaftarPilihanReservasi() {
        ArrayList<String> pilihan = new ArrayList<>();
        for (Reservasi r : daftarReservasi) {
            pilihan.add(r.getKodeReservasi() + " - " + r.getNamaPelanggan());
        }
        return pilihan;
    }

    public ArrayList<String> getDaftarPilihanMember() {
        ArrayList<String> pilihan = new ArrayList<>();
        for (Member m : dataMember.values()) {
            pilihan.add(m.getIdMember() + " - " + m.getNama());
        }
        return pilihan;
    }

    // Membaca log_transaksi.txt dan mengembalikannya sebagai String untuk TextArea
    public String bacaLogTransaksiTeks() {
        File fileLog = new File("log_transaksi.txt");
        if (!fileLog.exists()) {
            return "Belum ada log transaksi restoran.";
        }
        StringBuilder sb = new StringBuilder();
        try {
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            return "Gagal membuka file log.";
        }
        if (sb.length() == 0) {
            return "Log transaksi masih kosong.";
        }
        return sb.toString();
    }

    // ---------- Getter ----------
    public Member getMember(String id) { return dataMember.get(id); }
    public Reservasi getReservasiInt(int index) { return daftarReservasi.get(index); }
    public int getJumlahReservasi() { return daftarReservasi.size(); }
}
package com.mycompany.reservasiretoran;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

// MODUL 14: Controller untuk DashboardView.fxml
public class DashboardController {

    // Referensi ke aplikasi utama dan model (diisi setelah FXML dimuat)
    private ReservasiRetoran aplikasi;
    private Restoran restoran;

    // Nama variabel WAJIB identik dengan atribut fx:id di DashboardView.fxml
    @FXML private Label lblPetugas;
    @FXML private Label lblStatus;

    // ----- Tab 1: Form Reservasi -----
    @FXML private RadioButton rbMeja;
    @FXML private RadioButton rbAcara;
    @FXML private RadioButton rbVIP;
    @FXML private TextField tfNama;
    @FXML private TextField tfJumlah;
    @FXML private TextField tfJam;
    @FXML private DatePicker dpTanggal;
    @FXML private Label lblDetail;
    @FXML private TextField tfDetail;
    @FXML private ComboBox<String> cbArea;
    @FXML private CheckBox chkPreOrder;
    @FXML private TextArea taCatatan;
    @FXML private Label lblErrorNama;
    @FXML private Label lblErrorJumlah;
    @FXML private Label lblErrorJam;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblErrorDetail;
    @FXML private TextField tfCari;
    @FXML private ListView<String> lvReservasi;

    // ----- Tab 2: Member -----
    @FXML private TextField tfIdMember;
    @FXML private TextField tfNamaMember;
    @FXML private TextField tfEmail;
    @FXML private Label lblErrorIdMember;
    @FXML private Label lblErrorNamaMember;
    @FXML private Label lblErrorEmail;
    @FXML private TextArea taMember;

    // ----- Tab 3: Transaksi dan Log -----
    @FXML private ComboBox<String> cbReservasiTransaksi;
    @FXML private TextArea taLog;

    // Dipanggil otomatis oleh FXMLLoader setelah injeksi @FXML selesai
    @FXML
    public void initialize() {
        cbArea.getItems().addAll("Indoor", "Outdoor");
        cbArea.setValue("Indoor");
        dpTanggal.setValue(LocalDate.now());
    }

    // Dipanggil dari ReservasiRetoran setelah FXML dimuat, untuk menghubungkan Controller dengan model
    public void setAplikasi(ReservasiRetoran aplikasi, String namaPetugas) {
        this.aplikasi = aplikasi;
        this.restoran = aplikasi.getRestoranUtama();
        lblPetugas.setText("Petugas aktif: " + namaPetugas);

        muatDaftarReservasi("");
        muatDaftarMember();
        muatPilihanTransaksi();
        taLog.setText(restoran.bacaLogTransaksiTeks());
        tampilkanStatus("Dashboard siap digunakan.", true);
    }

    // =====================================================================
    // EVENT HANDLING (memanfaatkan parameter event)
    // =====================================================================

    // ActionEvent + getSource(): tiga RadioButton memakai satu method handler yang sama
    @FXML
    private void handlePilihJenis(ActionEvent event) {
        RadioButton sumber = (RadioButton) event.getSource();

        if (sumber.getId().equals("rbMeja")) {
            lblDetail.setText("Nomor Meja:");
            cbArea.setDisable(false);
        } else if (sumber.getId().equals("rbAcara")) {
            lblDetail.setText("Jenis Acara:");
            cbArea.setDisable(true);
        } else {
            lblDetail.setText("Nama Ruangan:");
            cbArea.setDisable(true);
        }
        tampilkanStatus("Jenis reservasi dipilih: " + sumber.getText(), true);
    }

    // ActionEvent + getSource(): tombol Simpan dan Reset memakai satu method handler yang sama
    @FXML
    private void handleOperasi(ActionEvent event) {
        Button sumberTombol = (Button) event.getSource();

        if (sumberTombol.getId().equals("btnSimpan")) {
            prosesSimpanReservasi();
        } else if (sumberTombol.getId().equals("btnReset")) {
            resetForm();
            tampilkanStatus("Form direset.", true);
        }
    }

    // KeyEvent + getCode(): tombol Enter pada kolom Jam memicu proses simpan
    @FXML
    private void handleTombolKeyboard(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesSimpanReservasi();
        }
    }

    // KeyEvent + getCode(): live search, dan tombol ESC menghapus kata kunci
    @FXML
    private void handleCari(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            tfCari.clear();
        }
        muatDaftarReservasi(tfCari.getText());
        tampilkanStatus("Pencarian: \"" + tfCari.getText() + "\"", true);
    }

    // MouseEvent + getClickCount(): klik ganda pada daftar menampilkan detail
    @FXML
    private void handleKlikDaftar(MouseEvent event) {
        if (event.getClickCount() == 2) {
            String kode = kodeTerpilih();
            if (kode == null) {
                return;
            }
            try {
                Reservasi r = restoran.cariReservasiByKode(kode);
                DialogHelper.tampilkanInfo("Detail Reservasi", r.getDetailTeks());
            } catch (ReservasiTidakDitemukanException e) {
                DialogHelper.tampilkanError("Data Tidak Ditemukan", e.getMessage());
            }
        }
    }

    // =====================================================================
    // VALIDASI INPUT dan ERROR HANDLING (Tab Reservasi)
    // =====================================================================
    private void prosesSimpanReservasi() {
        // Reset pesan error dan gaya sebelum validasi ulang
        resetErrorForm();
        boolean valid = true;

        String nama = tfNama.getText().trim();
        String jumlahTeks = tfJumlah.getText().trim();
        String jamTeks = tfJam.getText().trim();
        String detail = tfDetail.getText().trim();
        LocalDate tanggal = dpTanggal.getValue();

        // 1. Validasi keberadaan dan pola Regex (huruf dan spasi saja)
        if (nama.isEmpty()) {
            tampilkanErrorField(tfNama, lblErrorNama, "Nama wajib diisi.");
            valid = false;
        } else if (!nama.matches("[A-Za-z ]{2,30}")) {
            tampilkanErrorField(tfNama, lblErrorNama, "Nama hanya huruf dan spasi (2-30 karakter).");
            valid = false;
        }

        // 2. Validasi tipe data dan rentang nilai: jumlah orang
        int jumlah = 0;
        try {
            jumlah = Integer.parseInt(jumlahTeks);
            if (jumlah < 1 || jumlah > 30) {
                tampilkanErrorField(tfJumlah, lblErrorJumlah, "Jumlah orang harus 1 sampai 30.");
                valid = false;
            }
        } catch (NumberFormatException e) {
            tampilkanErrorField(tfJumlah, lblErrorJumlah, "Jumlah orang harus berupa angka bulat.");
            valid = false;
        }

        // 2b. Validasi tipe data dan rentang nilai: jam operasional
        int jam = 0;
        try {
            jam = Integer.parseInt(jamTeks);
            if (jam < 10 || jam > 22) {
                tampilkanErrorField(tfJam, lblErrorJam, "Jam operasional hanya 10 sampai 22.");
                valid = false;
            }
        } catch (NumberFormatException e) {
            tampilkanErrorField(tfJam, lblErrorJam, "Jam harus berupa angka bulat.");
            valid = false;
        }

        // 3. Validasi keberadaan dan aturan bisnis: tanggal
        if (tanggal == null) {
            tampilkanErrorField(dpTanggal, lblErrorTanggal, "Tanggal wajib dipilih.");
            valid = false;
        } else if (tanggal.isBefore(LocalDate.now())) {
            tampilkanErrorField(dpTanggal, lblErrorTanggal, "Tanggal tidak boleh sebelum hari ini.");
            valid = false;
        }

        // 4. Validasi isian detail sesuai jenis reservasi
        int nomorMeja = 0;
        if (rbMeja.isSelected()) {
            try {
                nomorMeja = Integer.parseInt(detail);
                if (nomorMeja < 1 || nomorMeja > 30) {
                    tampilkanErrorField(tfDetail, lblErrorDetail, "Nomor meja harus 1 sampai 30.");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                tampilkanErrorField(tfDetail, lblErrorDetail, "Nomor meja harus berupa angka.");
                valid = false;
            }
        } else if (detail.isEmpty()) {
            tampilkanErrorField(tfDetail, lblErrorDetail, "Kolom ini wajib diisi.");
            valid = false;
        }

        // Jika ada yang tidak valid, tampilkan peringatan dan hentikan proses
        if (!valid) {
            DialogHelper.tampilkanWarning("Validasi Gagal", "Periksa kembali isian form yang ditandai merah.");
            tampilkanStatus("Validasi gagal, data belum disimpan.", false);
            return;
        }

        // Semua validasi lolos: buat objek dan simpan ke model, dibungkus try-catch
        try {
            Reservasi baru;
            if (rbMeja.isSelected()) {
                baru = new ReservasiMeja(nama, jumlah, jam, nomorMeja, cbArea.getValue());
            } else if (rbAcara.isSelected()) {
                baru = new ReservasiAcara(nama, jumlah, jam, detail, "Paket A", 50000);
            } else {
                baru = new ReservasiVIP(nama, jumlah, jam, detail, 1);
            }
            baru.setTanggalReservasi(tanggal);
            baru.setCatatan(taCatatan.getText().trim());
            baru.setPreOrderMenu(chkPreOrder.isSelected());

            restoran.tambahReservasi(baru);

            muatDaftarReservasi("");
            muatPilihanTransaksi();
            DialogHelper.tampilkanInfo("Berhasil", "Reservasi " + baru.getKodeReservasi() + " atas nama " + nama + " berhasil disimpan.");
            tampilkanStatus("Reservasi " + baru.getKodeReservasi() + " berhasil disimpan.", true);
            resetForm();
        } catch (NullPointerException e) {
            DialogHelper.tampilkanError("Pilihan Belum Lengkap", "Ada pilihan pada form yang belum diisi.");
            tampilkanStatus("Gagal menyimpan: ada pilihan yang kosong.", false);
        } catch (Exception e) {
            DialogHelper.tampilkanError("Kesalahan Sistem", "Terjadi kesalahan saat menyimpan data. Silakan coba lagi.");
            e.printStackTrace();   // tetap dicatat di konsol untuk keperluan debugging
        }
    }

    // =====================================================================
    // ALERT DAN DIALOG (Tab Reservasi): Hapus dan Ubah Catatan
    // =====================================================================
    @FXML
    private void handleHapus() {
        String kode = kodeTerpilih();
        if (kode == null) {
            DialogHelper.tampilkanWarning("Belum Memilih", "Pilih satu reservasi pada daftar terlebih dahulu.");
            return;
        }

        // AlertType.CONFIRMATION: showAndWait() mengembalikan Optional<ButtonType>
        Optional<ButtonType> hasil = DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus Data Reservasi",
                "Apakah Anda yakin ingin menghapus reservasi " + kode + "?");

        // Cek apakah pengguna memilih OK (bukan Cancel atau menutup jendela)
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            try {
                restoran.hapusReservasi(kode);
                muatDaftarReservasi(tfCari.getText());
                muatPilihanTransaksi();
                DialogHelper.tampilkanInfo("Terhapus", "Reservasi " + kode + " telah dihapus.");
                tampilkanStatus("Reservasi " + kode + " dihapus.", true);
            } catch (ReservasiTidakDitemukanException e) {
                DialogHelper.tampilkanError("Gagal Menghapus", e.getMessage());
            }
        } else {
            tampilkanStatus("Penghapusan dibatalkan oleh pengguna.", true);
        }
    }

    @FXML
    private void handleUbahCatatan() {
        String kode = kodeTerpilih();
        if (kode == null) {
            DialogHelper.tampilkanWarning("Belum Memilih", "Pilih satu reservasi pada daftar terlebih dahulu.");
            return;
        }
        try {
            Reservasi r = restoran.cariReservasiByKode(kode);

            // TextInputDialog: hasilnya Optional<String>
            Optional<String> hasilInput = DialogHelper.mintaInput("Ubah Catatan", "Catatan reservasi " + kode,
                    "Masukkan catatan baru:", r.getCatatan());

            hasilInput.ifPresent(catatanBaru -> {
                r.setCatatan(catatanBaru.trim());
                tampilkanStatus("Catatan reservasi " + kode + " diperbarui.", true);
            });
        } catch (ReservasiTidakDitemukanException e) {
            DialogHelper.tampilkanError("Data Tidak Ditemukan", e.getMessage());
        }
    }

    // =====================================================================
    // TAB MEMBER: validasi Regex, keunikan ID, dan error handling
    // =====================================================================
    @FXML
    private void handleTambahMember() {
        lblErrorIdMember.setText("");
        tfIdMember.setStyle("");
        lblErrorNamaMember.setText("");
        tfNamaMember.setStyle("");
        lblErrorEmail.setText("");
        tfEmail.setStyle("");
        boolean valid = true;

        String id = tfIdMember.getText().trim();
        String nama = tfNamaMember.getText().trim();
        String email = tfEmail.getText().trim();

        // Validasi keberadaan, pola Regex, dan keunikan (aturan bisnis) pada ID
        if (id.isEmpty()) {
            tampilkanErrorField(tfIdMember, lblErrorIdMember, "ID Member wajib diisi.");
            valid = false;
        } else if (!id.matches("MBR\\d{3}")) {
            tampilkanErrorField(tfIdMember, lblErrorIdMember, "Format ID harus MBR diikuti 3 digit angka.");
            valid = false;
        } else if (restoran.getMember(id) != null) {
            tampilkanErrorField(tfIdMember, lblErrorIdMember, "ID " + id + " sudah terdaftar.");
            valid = false;
        }

        if (nama.isEmpty()) {
            tampilkanErrorField(tfNamaMember, lblErrorNamaMember, "Nama member wajib diisi.");
            valid = false;
        }

        // Validasi format email menggunakan Regex
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            tampilkanErrorField(tfEmail, lblErrorEmail, "Format email tidak valid.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanWarning("Validasi Gagal", "Data member belum lengkap atau tidak valid.");
            tampilkanStatus("Validasi member gagal.", false);
            return;
        }

        restoran.tambahMember(new Member(id, nama, email));
        muatDaftarMember();
        DialogHelper.tampilkanInfo("Berhasil", "Member " + nama + " (" + id + ") berhasil didaftarkan.");
        tampilkanStatus("Member " + id + " ditambahkan.", true);
        tfIdMember.clear();
        tfNamaMember.clear();
        tfEmail.clear();
    }

    // =====================================================================
    // TAB TRANSAKSI: ChoiceDialog + CONFIRMATION + Association
    // =====================================================================
    @FXML
    private void handleProsesTransaksi() {
        String pilihanReservasi = cbReservasiTransaksi.getValue();

        // Pilihan ComboBox bisa null jika pengguna belum memilih
        if (pilihanReservasi == null) {
            DialogHelper.tampilkanWarning("Belum Memilih", "Pilih reservasi yang akan diproses terlebih dahulu.");
            return;
        }

        ArrayList<String> daftarMember = restoran.getDaftarPilihanMember();
        if (daftarMember.isEmpty()) {
            DialogHelper.tampilkanWarning("Member Kosong", "Belum ada member terdaftar. Tambahkan member terlebih dahulu.");
            return;
        }

        String kodeReservasi = pilihanReservasi.split(" ")[0];

        // ChoiceDialog: pengguna memilih satu member dari daftar
        Optional<String> pilihMember = DialogHelper.pilihOpsi("Pilih Member", "Transaksi untuk reservasi " + kodeReservasi,
                "Member:", daftarMember);

        if (pilihMember.isPresent()) {
            String idMember = pilihMember.get().split(" ")[0];

            Optional<ButtonType> setuju = DialogHelper.konfirmasi("Konfirmasi Transaksi", "Proses Transaksi",
                    "Proses transaksi " + kodeReservasi + " untuk member " + idMember + "?");

            if (setuju.isPresent() && setuju.get() == ButtonType.OK) {
                try {
                    Member member = restoran.getMember(idMember);
                    Reservasi reservasi = restoran.cariReservasiByKode(kodeReservasi);

                    // Association: Member dan Reservasi dikirim sebagai parameter ke class layanan
                    String struk = TransaksiReservasi.prosesTransaksiTeks(member, reservasi);

                    taLog.setText(restoran.bacaLogTransaksiTeks());
                    DialogHelper.tampilkanInfo("Struk Transaksi", struk);
                    tampilkanStatus("Transaksi " + kodeReservasi + " berhasil diproses.", true);
                } catch (ReservasiTidakDitemukanException e) {
                    DialogHelper.tampilkanError("Transaksi Gagal", e.getMessage());
                }
            } else {
                tampilkanStatus("Transaksi dibatalkan oleh pengguna.", true);
            }
        } else {
            tampilkanStatus("Pemilihan member dibatalkan.", true);
        }
    }

    @FXML
    private void handleMuatLog() {
        taLog.setText(restoran.bacaLogTransaksiTeks());
        tampilkanStatus("Log transaksi dimuat ulang.", true);
    }

    // =====================================================================
    // MENU ATAS: Simpan Data dan Logout
    // =====================================================================
    @FXML
    private void handleSimpanData() {
        restoran.simpanDataKeFile();
        DialogHelper.tampilkanInfo("Data Tersimpan", "Seluruh data berhasil disimpan ke data_restoran.dat");
        tampilkanStatus("Data berhasil disimpan.", true);
    }

    @FXML
    private void handleLogout() {
        aplikasi.kembaliKeLogin();
    }

    // =====================================================================
    // METHOD HELPER
    // =====================================================================
    private void muatDaftarReservasi(String kataKunci) {
        lvReservasi.getItems().setAll(restoran.getBarisReservasi(kataKunci));
    }

    private void muatDaftarMember() {
        taMember.setText(restoran.getSemuaMemberTeks());
    }

    private void muatPilihanTransaksi() {
        cbReservasiTransaksi.getItems().setAll(restoran.getDaftarPilihanReservasi());
    }

    // Kode reservasi diambil dari kata pertama baris yang dipilih, contoh: "RSV-001"
    private String kodeTerpilih() {
        String dipilih = lvReservasi.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            return null;
        }
        return dipilih.split(" ")[0];
    }

    private void tampilkanErrorField(Control kolom, Label lblError, String pesan) {
        lblError.setText(pesan);
        kolom.setStyle("-fx-border-color: red;");
    }

    private void resetErrorForm() {
        lblErrorNama.setText("");
        lblErrorJumlah.setText("");
        lblErrorJam.setText("");
        lblErrorTanggal.setText("");
        lblErrorDetail.setText("");
        tfNama.setStyle("");
        tfJumlah.setStyle("");
        tfJam.setStyle("");
        dpTanggal.setStyle("");
        tfDetail.setStyle("");
    }

    private void resetForm() {
        resetErrorForm();
        tfNama.clear();
        tfJumlah.clear();
        tfJam.clear();
        tfDetail.clear();
        taCatatan.clear();
        chkPreOrder.setSelected(false);
        cbArea.setValue("Indoor");
        dpTanggal.setValue(LocalDate.now());
    }

    private void tampilkanStatus(String pesan, boolean sukses) {
        lblStatus.setText(pesan);
        if (sukses) {
            lblStatus.setStyle("-fx-text-fill: #1e6b34;");
        } else {
            lblStatus.setStyle("-fx-text-fill: #c0392b;");
        }
    }
}

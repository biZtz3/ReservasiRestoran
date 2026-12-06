package com.mycompany.reservasiretoran;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

// Class utama WAJIB mewarisi (extends) Application dari pustaka JavaFX
public class ReservasiRetoran extends Application {

    // Model utama dari tahap sebelumnya (tetap dipakai ulang)
    private Restoran restoranUtama;

    // Referensi Stage dan 2 Scene untuk perpindahan halaman
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    // Komponen Login
    private TextField tfUsername;
    private PasswordField pfPassword;
    private Label lblPesanLogin;

    // Komponen Dashboard yang perlu diperbarui secara dinamis
    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftar;
    private TextField tfCari;

    // Komponen form Tambah Reservasi
    private TextField tfNama;
    private TextField tfJumlah;
    private TextField tfJam;
    private ComboBox<String> cbJenis;
    private Label lblDetail;
    private TextField tfDetail;

    // Validasi input memakai throw dan throws
    static void validasiInput(String nama, int orang, int jam) throws Exception {
        if (nama.isEmpty()) {
            throw new Exception("Nama pelanggan tidak boleh kosong!");
        }
        if (orang < 1 || orang > 30) {
            throw new Exception("Jumlah orang harus 1 sampai 30!");
        }
        if (jam < 10 || jam > 22) {
            throw new Exception("Jam operasional hanya 10 sampai 22!");
        }
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Inisialisasi objek Restoran dan muat data biner (Deserialization Tahap 11)
        restoranUtama = new Restoran("Restoran Nusantara");
        restoranUtama.bukaRestoran();
        restoranUtama.muatDataDariFile();

        // Data awal hanya dibuat jika belum ada data tersimpan
        if (restoranUtama.getJumlahReservasi() == 0) {
            isiDataAwal();
        }

        // Membangun dua Scene berbeda
        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // === 1. PENGATURAN STAGE (WINDOW) ===
        primaryStage.setTitle("Reservasi Restoran - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);   // Ukuran dikunci khusus saat di halaman login
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        // Otomatis simpan data (Serialization) ketika jendela ditutup lewat tombol [X]
        primaryStage.setOnCloseRequest(event -> {
            restoranUtama.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private void isiDataAwal() {
        // AGREGASI: objek dibuat di luar, lalu dimasukkan lewat method (7 reservasi dan 3 member)
        restoranUtama.tambahReservasi(new ReservasiMeja("Andi", 4, 12, 5, "Indoor"));
        restoranUtama.tambahReservasi(new ReservasiMeja("Sinta", 2, 19, 12, "Outdoor"));
        restoranUtama.tambahReservasi(new ReservasiAcara("Budi", 20, 18, "Ulang Tahun", "Paket B", 85000));
        restoranUtama.tambahReservasi(new ReservasiAcara("Dewi", 12, 13, "Arisan", "Paket A", 65000));
        restoranUtama.tambahReservasi(new ReservasiMeja("Rafi", 3, 19, 7, "Indoor"));
        restoranUtama.tambahReservasi(new ReservasiVIP("Hendra", 8, 19, "VIP Anggrek", 3));
        restoranUtama.tambahReservasi(new ReservasiVIP("Maya", 6, 12, "VIP Melati", 2));

        restoranUtama.tambahMember(new Member("MBR001", "Andi"));
        restoranUtama.tambahMember(new Member("MBR002", "Sinta"));
        restoranUtama.tambahMember(new Member("MBR003", "Hendra"));
    }

    // SCENE 1: HALAMAN LOGIN (Menggunakan VBox, GridPane, dan HBox)
    private Scene buatSceneLogin() {
        // LAYOUT 1: VBox sebagai wadah vertikal utama halaman Login
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        // CONTROLS: Label
        Label lblJudul = new Label("LOGIN PETUGAS");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label lblSub = new Label(restoranUtama.getNamaRestoran());

        // LAYOUT 2: GridPane untuk form login (kolom 1 = Label, kolom 2 = isian)
        GridPane formLogin = new GridPane();
        formLogin.setHgap(10);
        formLogin.setVgap(10);
        formLogin.setAlignment(Pos.CENTER);

        // CONTROLS: TextField dan PasswordField
        tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");

        formLogin.add(new Label("Username:"), 0, 0);
        formLogin.add(tfUsername, 1, 0);
        formLogin.add(new Label("Password:"), 0, 1);
        formLogin.add(pfPassword, 1, 1);

        // LAYOUT 3: HBox untuk baris tombol
        // CONTROLS: Button
        Button btnMasuk = new Button("Masuk");
        Button btnReset = new Button("Reset");
        HBox barisTombol = new HBox(10, btnMasuk, btnReset);
        barisTombol.setAlignment(Pos.CENTER);

        lblPesanLogin = new Label("Petunjuk: username petugas, password resto123");
        lblPesanLogin.setStyle("-fx-text-fill: gray;");

        // === EVENT: ActionEvent ===
        btnMasuk.setOnAction(event -> prosesLogin());
        pfPassword.setOnAction(event -> prosesLogin());   // tekan Enter di PasswordField
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblPesanLogin.setText("Petunjuk: username petugas, password resto123");
            lblPesanLogin.setStyle("-fx-text-fill: gray;");
        });

        // === EVENT: MouseEvent (efek hover) ===
        aturEfekHover(btnMasuk);
        aturEfekHover(btnReset);

        rootLogin.getChildren().addAll(lblJudul, lblSub, formLogin, barisTombol, lblPesanLogin);
        return new Scene(rootLogin, 420, 320);
    }

    private void prosesLogin() {
        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();

        if (username.equals("petugas") && password.equals("resto123")) {
            lblPetugasAktif.setText("Petugas aktif: " + username);
            tampilkanSemuaReservasi();
            tampilkanStatus("Login berhasil. Selamat datang, " + username + "!", true);

            // PERPINDAHAN SCENE: ganti Scene di dalam Stage yang sama
            primaryStage.setTitle("Reservasi Restoran - Dashboard");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);    // jendela boleh diubah ukurannya di Dashboard
            primaryStage.setMinWidth(850);
            primaryStage.setMinHeight(550);
            primaryStage.setWidth(900);
            primaryStage.setHeight(600);
            primaryStage.centerOnScreen();

            tfUsername.clear();
            pfPassword.clear();
        } else {
            lblPesanLogin.setText("Login gagal! Username atau password salah.");
            lblPesanLogin.setStyle("-fx-text-fill: red;");
            pfPassword.clear();
        }
    }

    private void kembaliKeLogin() {
        primaryStage.setTitle("Reservasi Restoran - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.setWidth(420);
        primaryStage.setHeight(320);
        primaryStage.centerOnScreen();

        lblPesanLogin.setText("Anda sudah logout. Silakan login kembali.");
        lblPesanLogin.setStyle("-fx-text-fill: gray;");
    }

    // SCENE 2: DASHBOARD UTAMA (BorderPane + VBox + HBox + GridPane)
    private Scene buatSceneDashboard() {
        // LAYOUT 4: BorderPane sebagai kerangka utama (Top, Left, Center, Bottom)
        BorderPane rootDashboard = new BorderPane();

        // ----- TOP: navbar (HBox) -----
        Label lblJudulApp = new Label("RESERVASI " + restoranUtama.getNamaRestoran().toUpperCase());
        lblJudulApp.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        lblPetugasAktif = new Label("Petugas aktif: -");
        lblPetugasAktif.setStyle("-fx-text-fill: white;");
        Button btnLogout = new Button("Logout");

        HBox navbar = new HBox(25, lblJudulApp, lblPetugasAktif, btnLogout);
        navbar.setPadding(new Insets(12));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #2c3e50;");
        rootDashboard.setTop(navbar);

        // ----- LEFT: sidebar menu (VBox) -----
        Label lblMenu = new Label("MENU");
        lblMenu.setStyle("-fx-font-weight: bold;");
        Button btnReservasi = new Button("Daftar Reservasi");
        Button btnMember = new Button("Daftar Member");
        Button btnSimpan = new Button("Simpan Data");
        btnReservasi.setPrefWidth(150);
        btnMember.setPrefWidth(150);
        btnSimpan.setPrefWidth(150);
        lblStatistik = new Label();

        VBox sidebar = new VBox(10, lblMenu, btnReservasi, btnMember, btnSimpan, lblStatistik);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(180);
        sidebar.setStyle("-fx-background-color: #ecf0f1;");
        rootDashboard.setLeft(sidebar);

        // ----- CENTER: bar pencarian + daftar + form tambah -----
        // Bar pencarian (HBox)
        tfCari = new TextField();
        tfCari.setPromptText("Cari nama pelanggan (live search)...");
        tfCari.setPrefWidth(320);
        HBox barCari = new HBox(10, new Label("Cari:"), tfCari);
        barCari.setAlignment(Pos.CENTER_LEFT);

        // CONTROLS: TextArea untuk menampilkan daftar (hanya baca)
        taDaftar = new TextArea();
        taDaftar.setEditable(false);
        taDaftar.setPrefHeight(260);

        // Form Tambah Reservasi (GridPane)
        Label lblFormJudul = new Label("Tambah Reservasi Baru");
        lblFormJudul.setStyle("-fx-font-weight: bold;");

        tfNama = new TextField();
        tfJumlah = new TextField();
        tfJam = new TextField();
        // CONTROLS: ComboBox sebagai pemilih jenis reservasi
        cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Meja", "Acara", "VIP");
        cbJenis.setValue("Meja");
        lblDetail = new Label("Nomor Meja:");
        tfDetail = new TextField();
        Button btnTambah = new Button("Tambah Reservasi");

        GridPane formTambah = new GridPane();
        formTambah.setHgap(10);
        formTambah.setVgap(8);
        formTambah.add(new Label("Nama Pelanggan:"), 0, 0);
        formTambah.add(tfNama, 1, 0);
        formTambah.add(new Label("Jumlah Orang:"), 2, 0);
        formTambah.add(tfJumlah, 3, 0);
        formTambah.add(new Label("Jam (10-22):"), 0, 1);
        formTambah.add(tfJam, 1, 1);
        formTambah.add(new Label("Jenis:"), 2, 1);
        formTambah.add(cbJenis, 3, 1);
        formTambah.add(lblDetail, 0, 2);
        formTambah.add(tfDetail, 1, 2);
        formTambah.add(btnTambah, 3, 2);

        VBox centerBox = new VBox(10, barCari, taDaftar, lblFormJudul, formTambah);
        centerBox.setPadding(new Insets(15));
        rootDashboard.setCenter(centerBox);

        // ----- BOTTOM: status bar (HBox) -----
        lblStatusBar = new Label("Siap.");
        HBox statusBar = new HBox(lblStatusBar);
        statusBar.setPadding(new Insets(8));
        statusBar.setStyle("-fx-background-color: #bdc3c7;");
        rootDashboard.setBottom(statusBar);

        // =================== EVENT HANDLER ===================
        // --- ActionEvent: klik tombol ---
        btnReservasi.setOnAction(event -> {
            tampilkanSemuaReservasi();
            tampilkanStatus("Menampilkan seluruh reservasi.", true);
        });
        btnMember.setOnAction(event -> {
            taDaftar.setText(restoranUtama.getSemuaMemberTeks());
            tampilkanStatus("Menampilkan daftar member (" + restoranUtama.getJumlahMember() + " member).", true);
        });
        btnSimpan.setOnAction(event -> {
            restoranUtama.simpanDataKeFile();
            tampilkanStatus("Data berhasil disimpan ke data_restoran.dat", true);
        });
        btnLogout.setOnAction(event -> kembaliKeLogin());

        // --- ActionEvent: pilihan ComboBox mengubah label isian detail ---
        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if (jenis.equals("Meja")) {
                lblDetail.setText("Nomor Meja:");
            } else if (jenis.equals("Acara")) {
                lblDetail.setText("Jenis Acara:");
            } else {
                lblDetail.setText("Nama Ruangan:");
            }
        });

        // --- ActionEvent: tombol Tambah Reservasi (terhubung ke model) ---
        btnTambah.setOnAction(event -> tambahReservasiDariForm());

        // --- KeyEvent: live search setiap huruf diketik ---
        tfCari.setOnKeyReleased(event -> {
            taDaftar.setText(restoranUtama.cariReservasiLiveTeks(tfCari.getText()));
            tampilkanStatus("Pencarian: \"" + tfCari.getText() + "\"", true);
        });

        // --- KeyEvent: shortcut tombol ESC untuk menghapus pencarian ---
        tfCari.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfCari.clear();
                tampilkanSemuaReservasi();
                tampilkanStatus("Pencarian dihapus (ESC).", true);
            }
        });

        // --- MouseEvent: double-click pada daftar memuat ulang data ---
        taDaftar.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tampilkanSemuaReservasi();
                tampilkanStatus("Double-click: daftar reservasi dimuat ulang.", true);
            }
        });

        // --- MouseEvent: efek hover pada tombol ---
        aturEfekHover(btnReservasi);
        aturEfekHover(btnMember);
        aturEfekHover(btnSimpan);
        aturEfekHover(btnTambah);
        aturEfekHover(btnLogout);

        tampilkanSemuaReservasi();
        return new Scene(rootDashboard, 900, 600);
    }

    // Membaca isian form, memvalidasi, lalu menambah objek ke model Restoran
    private void tambahReservasiDariForm() {
        try {
            String nama = tfNama.getText().trim();
            int orang = Integer.parseInt(tfJumlah.getText().trim());
            int jam = Integer.parseInt(tfJam.getText().trim());
            String detail = tfDetail.getText().trim();

            validasiInput(nama, orang, jam);

            String jenis = cbJenis.getValue();
            if (jenis.equals("Meja")) {
                int meja = Integer.parseInt(detail);
                restoranUtama.tambahReservasi(new ReservasiMeja(nama, orang, jam, meja, "Indoor"));
            } else if (jenis.equals("Acara")) {
                restoranUtama.tambahReservasi(new ReservasiAcara(nama, orang, jam, detail, "Paket A", 50000));
            } else {
                restoranUtama.tambahReservasi(new ReservasiVIP(nama, orang, jam, detail, 1));
            }

            tampilkanSemuaReservasi();
            tampilkanStatus("Reservasi atas nama " + nama + " berhasil ditambahkan.", true);

            tfNama.clear();
            tfJumlah.clear();
            tfJam.clear();
            tfDetail.clear();
        } catch (NumberFormatException e) {
            tampilkanStatus("Error: jumlah orang, jam, dan nomor meja harus berupa angka!", false);
        } catch (Exception e) {
            tampilkanStatus("Error: " + e.getMessage(), false);
        }
    }

    // ---------- Method helper ----------
    private void tampilkanSemuaReservasi() {
        taDaftar.setText(restoranUtama.getSemuaReservasiTeks());
        lblStatistik.setText("Total reservasi: " + restoranUtama.getJumlahReservasi()
                + "\nTotal member: " + restoranUtama.getJumlahMember());
    }

    private void tampilkanStatus(String pesan, boolean sukses) {
        lblStatusBar.setText(pesan);
        if (sukses) {
            lblStatusBar.setStyle("-fx-text-fill: #1e6b34;");
        } else {
            lblStatusBar.setStyle("-fx-text-fill: #c0392b;");
        }
    }

    private void aturEfekHover(Button tombol) {
        tombol.setOnMouseEntered(event -> tombol.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;"));
        tombol.setOnMouseExited(event -> tombol.setStyle(""));
    }

    // Titik awal program: launch() menginisialisasi JavaFX dan memanggil start()
    public static void main(String[] args) {
        launch(args);
    }
}
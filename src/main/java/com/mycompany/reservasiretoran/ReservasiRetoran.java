package com.mycompany.reservasiretoran;

import java.io.IOException;
import java.util.Optional;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

// MODUL 14: Java programmatic mengatur Stage, WindowEvent, Scene Login, dan pemuatan FXML.
// Scene Dashboard dibuat secara deklaratif di DashboardView.fxml (Controller: DashboardController).
public class ReservasiRetoran extends Application {

    // Model utama dari tahap sebelumnya (tetap dipakai ulang)
    private Restoran restoranUtama;

    // Referensi Stage dan Scene Login
    private Stage primaryStage;
    private Scene sceneLogin;

    // Komponen Login
    private TextField tfUsername;
    private PasswordField pfPassword;
    private Label lblErrorUsername;
    private Label lblErrorPassword;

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

        sceneLogin = buatSceneLogin();

        // === PENGATURAN STAGE (WINDOW) ===
        primaryStage.setTitle("Reservasi Restoran - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(380);
        primaryStage.centerOnScreen();

        // WindowEvent: konfirmasi sebelum jendela ditutup lewat tombol [X]
        primaryStage.setOnCloseRequest(event -> {
            Optional<ButtonType> hasil = DialogHelper.konfirmasi("Konfirmasi Keluar", "Tutup Aplikasi",
                    "Data akan disimpan otomatis. Apakah Anda yakin ingin keluar?");

            if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
                restoranUtama.simpanDataKeFile();
                System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
            } else {
                event.consume();   // membatalkan penutupan jendela
            }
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

        restoranUtama.tambahMember(new Member("MBR001", "Andi", "andi@email.com"));
        restoranUtama.tambahMember(new Member("MBR002", "Sinta", "sinta@email.com"));
        restoranUtama.tambahMember(new Member("MBR003", "Hendra", "hendra@email.com"));
    }

    // Dipakai oleh DashboardController
    public Restoran getRestoranUtama() {
        return restoranUtama;
    }

    // =====================================================================
    // SCENE 1: HALAMAN LOGIN (Java programmatic, lengkap dengan validasi dan event)
    // =====================================================================
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(10);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("LOGIN PETUGAS");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label lblSub = new Label(restoranUtama.getNamaRestoran());

        tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        lblErrorUsername = new Label("");
        lblErrorUsername.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
        lblErrorUsername.setMinHeight(14);

        pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        lblErrorPassword = new Label("");
        lblErrorPassword.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
        lblErrorPassword.setMinHeight(14);

        GridPane formLogin = new GridPane();
        formLogin.setHgap(10);
        formLogin.setVgap(2);
        formLogin.setAlignment(Pos.CENTER);
        formLogin.add(new Label("Username:"), 0, 0);
        formLogin.add(tfUsername, 1, 0);
        formLogin.add(lblErrorUsername, 1, 1);
        formLogin.add(new Label("Password:"), 0, 2);
        formLogin.add(pfPassword, 1, 2);
        formLogin.add(lblErrorPassword, 1, 3);

        Button btnMasuk = new Button("Masuk");
        Button btnReset = new Button("Reset");
        HBox barisTombol = new HBox(10, btnMasuk, btnReset);
        barisTombol.setAlignment(Pos.CENTER);

        Label lblPetunjuk = new Label("Petunjuk: username petugas, password resto123");
        lblPetunjuk.setStyle("-fx-text-fill: gray;");

        // === EVENT ===
        btnMasuk.setOnAction(event -> prosesLogin());

        // KeyEvent + getCode(): tombol Enter pada kolom password memicu login
        pfPassword.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                prosesLogin();
            }
        });

        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            hapusErrorLogin();
        });

        rootLogin.getChildren().addAll(lblJudul, lblSub, formLogin, barisTombol, lblPetunjuk);
        return new Scene(rootLogin, 420, 380);
    }

    private void hapusErrorLogin() {
        lblErrorUsername.setText("");
        tfUsername.setStyle("");
        lblErrorPassword.setText("");
        pfPassword.setStyle("");
    }

    private void prosesLogin() {
        hapusErrorLogin();
        boolean valid = true;

        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();

        // Validasi keberadaan
        if (username.isEmpty()) {
            lblErrorUsername.setText("Username wajib diisi.");
            tfUsername.setStyle("-fx-border-color: red;");
            valid = false;
        }

        // Validasi keberadaan dan panjang karakter
        if (password.isEmpty()) {
            lblErrorPassword.setText("Password wajib diisi.");
            pfPassword.setStyle("-fx-border-color: red;");
            valid = false;
        } else if (password.length() < 6) {
            lblErrorPassword.setText("Password minimal 6 karakter.");
            pfPassword.setStyle("-fx-border-color: red;");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanWarning("Validasi Gagal", "Username dan password harus diisi dengan benar.");
            return;
        }

        if (username.equals("petugas") && password.equals("resto123")) {
            tampilkanDashboard(username);
            tfUsername.clear();
            pfPassword.clear();
        } else {
            DialogHelper.tampilkanError("Login Gagal", "Username atau password salah.");
            pfPassword.clear();
        }
    }

    // =====================================================================
    // SCENE 2: DASHBOARD (dimuat dari FXML, dibungkus error handling)
    // =====================================================================
    private void tampilkanDashboard(String username) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DashboardView.fxml"));
            Parent root = loader.load();

            // Menghubungkan Controller dengan model dan aplikasi utama
            DashboardController controller = loader.getController();
            controller.setAplikasi(this, username);

            Scene sceneDashboard = new Scene(root, 1100, 720);

            // PERPINDAHAN SCENE: ganti Scene di dalam Stage yang sama
            primaryStage.setTitle("Reservasi Restoran - Dashboard");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(650);
            primaryStage.setWidth(1100);
            primaryStage.setHeight(720);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            // Termasuk LoadException: sintaks FXML salah atau nama class fx:controller salah
            DialogHelper.tampilkanError("Gagal Memuat Tampilan", "File DashboardView.fxml gagal dimuat: " + e.getMessage());
        } catch (IllegalStateException | NullPointerException e) {
            // Terjadi jika file FXML tidak ditemukan (salah jalur) atau injeksi @FXML gagal
            DialogHelper.tampilkanError("File Tidak Ditemukan", "DashboardView.fxml tidak ditemukan. Periksa folder resources.");
        }
    }

    public void kembaliKeLogin() {
        primaryStage.setTitle("Reservasi Restoran - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(380);
        primaryStage.setWidth(420);
        primaryStage.setHeight(380);
        primaryStage.centerOnScreen();
        hapusErrorLogin();
    }

    // Titik awal program: launch() menginisialisasi JavaFX dan memanggil start()
    public static void main(String[] args) {
        launch(args);
    }
}
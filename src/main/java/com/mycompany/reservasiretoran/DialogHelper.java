package com.mycompany.reservasiretoran;

import java.util.ArrayList;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

// MODUL 14: kumpulan method reusable untuk Alert dan Dialog.
// Dipakai bersama oleh kode Java murni (ReservasiRetoran) dan Controller FXML.
public class DialogHelper {

    // Method pembantu agar tidak mengulang kode pembuatan Alert
    private static void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);   // menghilangkan sub-judul agar tampilan ringkas
        alert.setContentText(pesan);
        alert.showAndWait();         // menampilkan dialog dan menunggu respons pengguna
    }

    // AlertType.INFORMATION: keberhasilan atau status netral
    public static void tampilkanInfo(String judul, String pesan) {
        tampilkanAlert(AlertType.INFORMATION, judul, pesan);
    }

    // AlertType.WARNING: peringatan yang tidak fatal
    public static void tampilkanWarning(String judul, String pesan) {
        tampilkanAlert(AlertType.WARNING, judul, pesan);
    }

    // AlertType.ERROR: kegagalan atau kesalahan sistem
    public static void tampilkanError(String judul, String pesan) {
        tampilkanAlert(AlertType.ERROR, judul, pesan);
    }

    // AlertType.CONFIRMATION: mengembalikan Optional<ButtonType> (tombol yang dipilih pengguna)
    public static Optional<ButtonType> konfirmasi(String judul, String header, String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        return alert.showAndWait();
    }

    // TextInputDialog: meminta satu masukan teks singkat
    public static Optional<String> mintaInput(String judul, String header, String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }

    // ChoiceDialog<T>: meminta pengguna memilih satu opsi dari daftar
    public static Optional<String> pilihOpsi(String judul, String header, String label, ArrayList<String> opsi) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(opsi.get(0), opsi);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}
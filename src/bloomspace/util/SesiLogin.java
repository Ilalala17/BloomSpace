package bloomspace.util;

import bloomspace.model.Promo;
import bloomspace.view.LoginFrame;
import bloomspace.view.MenuUtamaFrame;

import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * Menyimpan status sesi login dan promo yang diklaim selama aplikasi berjalan.
 * Digunakan untuk membatasi fitur pemesanan, custom bouquet, keranjang,
 * klaim promo, dan lacak pesanan agar hanya bisa diakses setelah login.
 */
public final class SesiLogin {

    private static int idPengguna;
    private static String nama;
    private static String role; // "USER" atau "ADMIN"
    private static Promo promoDiklaim;

    private SesiLogin() {
    }

    public static void login(String namaPengguna, String rolePengguna) {
        login(0, namaPengguna, rolePengguna);
    }

    public static void login(int id, String namaPengguna, String rolePengguna) {
        idPengguna = id;
        nama = namaPengguna;
        role = rolePengguna;
    }

    public static void logout() {
        idPengguna = 0;
        nama = null;
        role = null;
    }

    public static int getIdPengguna() {
        return idPengguna;
    }

    public static boolean isLoggedIn() {
        return nama != null && !nama.isBlank();
    }

    public static String getNama() {
        return nama;
    }

    public static String getRole() {
        return role;
    }

    public static boolean isAdmin() {
        return isLoggedIn() && "ADMIN".equalsIgnoreCase(role);
    }

    public static Promo getPromoDiklaim() {
        return promoDiklaim;
    }

    public static void setPromoDiklaim(Promo promo) {
        promoDiklaim = promo;
    }

    public static void clearPromoDiklaim() {
        promoDiklaim = null;
    }

    /**
     * Memeriksa apakah user sudah login. Jika belum, menampilkan pesan ramah
     * lalu membuka halaman LoginFrame pada tab User.
     */
    public static boolean wajibLogin(Component parent, MenuUtamaFrame parentHome, String namaFitur) {
        if (isLoggedIn()) {
            return true;
        }
        String fitur = (namaFitur == null || namaFitur.isBlank()) ? "fitur ini" : namaFitur;
        int pilihan = JOptionPane.showConfirmDialog(
                parent,
                "Silakan masuk (login) terlebih dahulu untuk menggunakan " + fitur + ".\n"
                        + "Buka halaman login sekarang?",
                "Login Diperlukan - BloomSpace",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );
        if (pilihan == JOptionPane.YES_OPTION) {
            new LoginFrame(LoginFrame.Role.USER, parentHome).setVisible(true);
        }
        return false;
    }
}

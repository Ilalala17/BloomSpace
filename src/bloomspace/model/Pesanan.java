package bloomspace.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Data utama satu pesanan pelanggan.
 * Menyimpan kategori pesanan, tanggal, total harga, status, metode pembayaran,
 * dan daftar DetailPesanan; membuatPesanan() menyiapkan data awal pesanan.
 */
public class Pesanan {

    private int idPesanan;
    private int idUser;
    private String kategoriPesanan;
    private Date tanggalPesanan;
    private double totalHarga;
    private String statusPesanan;
    private String metodePembayaran;
    private String catatan;
    private final List<DetailPesanan> daftarDetail = new ArrayList<>();

    public Pesanan() {
    }

    public void membuatPesanan() {
        if (tanggalPesanan == null) {
            tanggalPesanan = new Date();
        }
        if (statusPesanan == null || statusPesanan.isBlank()) {
            statusPesanan = StatusPesanan.MENUNGGU.keDatabase();
        }
        hitungTotalHarga();
    }

    public double hitungTotalHarga() {
        double total = 0;
        for (DetailPesanan detail : daftarDetail) {
            total += detail.hitungSubtotal();
        }
        if (!daftarDetail.isEmpty()) {
            totalHarga = total;
        }
        return totalHarga;
    }

    public void memilihBunga() {
        System.out.println("Pemilihan bunga dilakukan pada proses Custom Bouquet.");
    }

    public void memilihWarna() {
        System.out.println("Pemilihan warna pembungkus dicatat pada detail buket custom.");
    }

    public void menggunakanPembungkus() {
        System.out.println("Pembungkus buket custom dicatat pada detail buket custom.");
    }

    public void menambahkanAksesoris() {
        System.out.println("Aksesoris buket custom dicatat pada detail buket custom.");
    }

    public void tambahDetail(DetailPesanan detail) {
        if (detail != null) {
            daftarDetail.add(detail);
        }
    }

    public int getIdPesanan() {
        return idPesanan;
    }

    public void setIdPesanan(int idPesanan) {
        this.idPesanan = idPesanan;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getKategoriPesanan() {
        return kategoriPesanan;
    }

    public void setKategoriPesanan(String kategoriPesanan) {
        this.kategoriPesanan = kategoriPesanan;
    }

    public Date getTanggalPesanan() {
        return tanggalPesanan;
    }

    public void setTanggalPesanan(Date tanggalPesanan) {
        this.tanggalPesanan = tanggalPesanan;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public String getStatusPesanan() {
        return statusPesanan;
    }

    public void setStatusPesanan(String statusPesanan) {
        this.statusPesanan = statusPesanan;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public List<DetailPesanan> getDaftarDetail() {
        return daftarDetail;
    }
}

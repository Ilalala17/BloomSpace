package bloomspace.model;

import java.util.Date;

/**
 * Data pembayaran sebuah pesanan yang dicatat setelah checkout.
 * Menyimpan metode pembayaran, status, jumlah bayar, dan rincian biaya;
 * tidak menggunakan payment gateway sehingga konfirmasi dilakukan admin.
 */
public class Pembayaran {

    private int idPembayaran;
    private String metodePembayaran;
    private Date tanggalPembayaran;
    private double jumlahBayar;
    private String statusPembayaran;

    private double ongkir;
    private double potonganPromo;
    private double biayaAksesoris;
    private double biayaPembungkus;
    private double subtotalProduk;

    public Pembayaran() {
        this.statusPembayaran = "menunggu";
    }

    public void pilihMetodePembayaran() {
        if (metodePembayaran == null || metodePembayaran.isBlank()) {
            this.metodePembayaran = MetodePembayaran.TRANSFER.name();
        }
    }

    public void pilihMetodePembayaran(MetodePembayaran metode) {
        if (metode != null) {
            this.metodePembayaran = metode.name();
        }
    }

    public void konfirmasiPembayaran() {
        this.statusPembayaran = "terkonfirmasi";
        this.tanggalPembayaran = new Date();
    }

    public String cekStatusPembayaran() {
        return statusPembayaran;
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(int idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public Date getTanggalPembayaran() {
        return tanggalPembayaran;
    }

    public void setTanggalPembayaran(Date tanggalPembayaran) {
        this.tanggalPembayaran = tanggalPembayaran;
    }

    public double getJumlahBayar() {
        return jumlahBayar;
    }

    public void setJumlahBayar(double jumlahBayar) {
        this.jumlahBayar = jumlahBayar;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }

    public double getOngkir() {
        return ongkir;
    }

    public void setOngkir(double ongkir) {
        this.ongkir = ongkir;
    }

    public double getPotonganPromo() {
        return potonganPromo;
    }

    public void setPotonganPromo(double potonganPromo) {
        this.potonganPromo = potonganPromo;
    }

    public double getBiayaAksesoris() {
        return biayaAksesoris;
    }

    public void setBiayaAksesoris(double biayaAksesoris) {
        this.biayaAksesoris = biayaAksesoris;
    }

    public double getBiayaPembungkus() {
        return biayaPembungkus;
    }

    public void setBiayaPembungkus(double biayaPembungkus) {
        this.biayaPembungkus = biayaPembungkus;
    }

    public double getSubtotalProduk() {
        return subtotalProduk;
    }

    public void setSubtotalProduk(double subtotalProduk) {
        this.subtotalProduk = subtotalProduk;
    }
}

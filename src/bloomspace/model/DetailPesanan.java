package bloomspace.model;

/**
 * Rincian satu item yang dipesan dalam sebuah pesanan.
 * Menyimpan jenis dan nama item, jumlah, harga satuan, biaya tambahan,
 * serta subtotal; hitungSubtotal() menghitung subtotal baris pesanan.
 */
public class DetailPesanan {

    private int idDetailPesanan;
    private String jenisItem;
    private String namaItem;
    private int jumlah;
    private double hargaSatuan;
    private double biayaPembungkus;
    private double biayaAksesoris;
    private double potonganPromo;
    private double subtotal;

    public DetailPesanan() {
    }

    public double hitungSubtotal() {
        subtotal = hargaSatuan * jumlah;
        return subtotal;
    }

    public void tampilkanDetail() {
        System.out.println("Detail Pesanan: " + namaItem + " (" + jenisItem + ")");
        System.out.println("Jumlah       : " + jumlah);
        System.out.println("Harga satuan : " + hargaSatuan);
        System.out.println("Subtotal     : " + subtotal);
    }

    public int getIdDetailPesanan() {
        return idDetailPesanan;
    }

    public void setIdDetailPesanan(int idDetailPesanan) {
        this.idDetailPesanan = idDetailPesanan;
    }

    public String getJenisItem() {
        return jenisItem;
    }

    public void setJenisItem(String jenisItem) {
        this.jenisItem = jenisItem;
    }

    public String getNamaItem() {
        return namaItem;
    }

    public void setNamaItem(String namaItem) {
        this.namaItem = namaItem;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public double getBiayaPembungkus() {
        return biayaPembungkus;
    }

    public void setBiayaPembungkus(double biayaPembungkus) {
        this.biayaPembungkus = biayaPembungkus;
    }

    public double getBiayaAksesoris() {
        return biayaAksesoris;
    }

    public void setBiayaAksesoris(double biayaAksesoris) {
        this.biayaAksesoris = biayaAksesoris;
    }

    public double getPotonganPromo() {
        return potonganPromo;
    }

    public void setPotonganPromo(double potonganPromo) {
        this.potonganPromo = potonganPromo;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}

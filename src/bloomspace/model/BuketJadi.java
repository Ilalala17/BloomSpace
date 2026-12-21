package bloomspace.model;

/**
 * Produk buket yang sudah dirangkai dan siap dipilih customer di katalog.
 * Mewarisi Produk dan menyimpan nama serta deskripsi/komposisi buket;
 * tampilkanDetail() menampilkan informasi lengkap buket.
 */
public class BuketJadi extends Produk {

    private int idBuket;
    private String namaBuket;
    private String deskripsi;

    public BuketJadi() {
    }

    public BuketJadi(int idBuket, String namaBuket, String deskripsi, double harga, int stok) {
        super(harga, stok);
        this.idBuket = idBuket;
        this.namaBuket = namaBuket;
        this.deskripsi = deskripsi;
    }

    public int getIdBuket() {
        return idBuket;
    }

    public void setIdBuket(int idBuket) {
        this.idBuket = idBuket;
    }

    public String getNamaBuket() {
        return namaBuket;
    }

    public void setNamaBuket(String namaBuket) {
        this.namaBuket = namaBuket;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    @Override
    public int cekStok() {
        return super.cekStok();
    }

    @Override
    public void ubahStok(int jumlah) {
        super.ubahStok(jumlah);
    }

    public void tampilkanDetail() {
        System.out.println("Buket Jadi: " + namaBuket);
        System.out.println("Komposisi : " + deskripsi);
        System.out.println("Harga     : " + harga);
        System.out.println("Stok      : " + cekStok());
    }
}

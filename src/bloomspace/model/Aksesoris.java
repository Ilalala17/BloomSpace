package bloomspace.model;

/**
 * Data aksesoris tambahan buket, termasuk kartu ucapan yang dipilih customer.
 * Mewarisi Produk dan menyimpan nama serta kategori aksesoris;
 * hitungHarga() mengembalikan harga satu aksesoris.
 */
public class Aksesoris extends Produk {

    private int idAksesoris;
    private String namaAksesoris;
    private String kategori;

    public Aksesoris() {
    }

    public Aksesoris(int idAksesoris, String namaAksesoris, String kategori, double harga, int stok) {
        super(harga, stok);
        this.idAksesoris = idAksesoris;
        this.namaAksesoris = namaAksesoris;
        this.kategori = kategori;
    }

    public int getIdAksesoris() {
        return idAksesoris;
    }

    public void setIdAksesoris(int idAksesoris) {
        this.idAksesoris = idAksesoris;
    }

    public String getNamaAksesoris() {
        return namaAksesoris;
    }

    public void setNamaAksesoris(String namaAksesoris) {
        this.namaAksesoris = namaAksesoris;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    @Override
    public int cekStok() {
        return super.cekStok();
    }

    public double hitungHarga() {
        return getHarga();
    }

    public void tampilkanAksesoris() {
        System.out.println("Aksesoris: " + namaAksesoris + " (" + kategori + ")"
                + ", harga: " + getHarga() + ", stok: " + cekStok());
    }
}

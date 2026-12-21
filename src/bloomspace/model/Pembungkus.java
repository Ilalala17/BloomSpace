package bloomspace.model;

/**
 * Data pembungkus (wrapping) buket yang dapat dipilih untuk buket custom.
 * Mewarisi Produk dan menyimpan jenis pembungkus beserta harga dan stoknya;
 * tampilkanPembungkus() menampilkan informasi pembungkus.
 */
public class Pembungkus extends Produk {

    private int idPembungkus;
    private String jenisPembungkus;

    public Pembungkus() {
    }

    public Pembungkus(int idPembungkus, String jenisPembungkus, double harga, int stok) {
        super(harga, stok);
        this.idPembungkus = idPembungkus;
        this.jenisPembungkus = jenisPembungkus;
    }

    public int getIdPembungkus() {
        return idPembungkus;
    }

    public void setIdPembungkus(int idPembungkus) {
        this.idPembungkus = idPembungkus;
    }

    public String getJenisPembungkus() {
        return jenisPembungkus;
    }

    public void setJenisPembungkus(String jenisPembungkus) {
        this.jenisPembungkus = jenisPembungkus;
    }

    @Override
    public int cekStok() {
        return super.cekStok();
    }

    @Override
    public void ubahStok(int jumlah) {
        super.ubahStok(jumlah);
    }

    public void tampilkanPembungkus() {
        System.out.println("Pembungkus: " + jenisPembungkus
                + ", harga: " + harga + ", stok: " + cekStok());
    }
}

package bloomspace.model;

/**
 * Data jenis bunga yang dapat dipilih customer untuk merangkai buket custom.
 * Mewarisi Produk dan menyimpan tipe, warna, serta harga per tangkai;
 * hitungHarga() mengembalikan harga satu tangkai bunga.
 */
public class Bunga extends Produk {

    private int idBunga;
    private String tipeBunga;
    private String warnaBunga;
    private double hargaTangkai;

    public Bunga() {
    }

    public Bunga(int idBunga, String tipeBunga, String warnaBunga, double hargaTangkai, int stok) {
        super(hargaTangkai, stok);
        this.idBunga = idBunga;
        this.tipeBunga = tipeBunga;
        this.warnaBunga = warnaBunga;
        this.hargaTangkai = hargaTangkai;
    }

    public int getIdBunga() {
        return idBunga;
    }

    public void setIdBunga(int idBunga) {
        this.idBunga = idBunga;
    }

    public String getTipeBunga() {
        return tipeBunga;
    }

    public void setTipeBunga(String tipeBunga) {
        this.tipeBunga = tipeBunga;
    }

    public String getWarnaBunga() {
        return warnaBunga;
    }

    public void setWarnaBunga(String warnaBunga) {
        this.warnaBunga = warnaBunga;
    }

    public double getHargaTangkai() {
        return hargaTangkai;
    }

    public void setHargaTangkai(double hargaTangkai) {
        this.hargaTangkai = hargaTangkai;
        super.setHarga(hargaTangkai);
    }

    @Override
    public void setHarga(double harga) {
        super.setHarga(harga);
        this.hargaTangkai = harga;
    }

    @Override
    public int cekStok() {
        return super.cekStok();
    }

    public double hitungHarga() {
        return hargaTangkai;
    }

    public void tampilkanBunga() {
        System.out.println("Bunga: " + tipeBunga + " " + warnaBunga
                + ", harga/tangkai: " + hargaTangkai + ", stok: " + cekStok());
    }
}

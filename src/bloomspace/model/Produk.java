package bloomspace.model;

import bloomspace.interfaces.DapatDikelola;

/**
 * Kelas abstrak induk untuk seluruh produk toko (buket, bunga, pembungkus, aksesoris).
 * Menyimpan harga dan stok serta mengimplementasikan kontrak DapatDikelola
 * untuk pengecekan dan perubahan stok.
 */
public abstract class Produk implements DapatDikelola {

    protected double harga;
    protected int stok;

    public Produk() {
    }

    public Produk(double harga, int stok) {
        this.harga = harga;
        this.stok = stok;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    @Override
    public int cekStok() {
        return stok;
    }

    @Override
    public void ubahStok(int jumlah) {
        this.stok = Math.max(0, jumlah);
    }
}

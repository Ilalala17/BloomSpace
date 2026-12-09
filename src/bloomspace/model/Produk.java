package bloomspace.model;

import bloomspace.interfaces.DapatDipesan;

/**
 * Kelas abstrak induk untuk seluruh produk buket.
 * Nanti berisi atribut umum produk dan method abstrak hitungHarga()
 * yang menjadi dasar polimorfisme BuketSiapPilih dan BuketCustom.
 */
public abstract class Produk implements DapatDipesan {
}

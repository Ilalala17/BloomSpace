package bloomspace.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Keranjang belanja sementara milik customer selama sesi aplikasi.
 * Menyimpan daftar ItemKeranjang serta menyediakan operasi tambah item,
 * hapus item, ubah jumlah, hitung total, dan kosongkan keranjang.
 */
public class Keranjang {

    private int idKeranjang;
    private double totalHarga;
    private final List<ItemKeranjang> daftarItem = new ArrayList<>();
    private int nomorItemBerikutnya = 1;

    public Keranjang() {
    }

    public Keranjang(int idKeranjang) {
        this.idKeranjang = idKeranjang;
    }

    public void tambahItem(ItemKeranjang item) {
        if (item == null || item.getJumlah() <= 0) {
            return;
        }
        if (ItemKeranjang.JENIS_BUKET_JADI.equals(item.getJenisItem())) {
            for (ItemKeranjang tersimpan : daftarItem) {
                if (ItemKeranjang.JENIS_BUKET_JADI.equals(tersimpan.getJenisItem())
                        && tersimpan.getIdReferensi() == item.getIdReferensi()) {
                    tersimpan.ubahJumlah(tersimpan.getJumlah() + item.getJumlah());
                    hitungTotal();
                    return;
                }
            }
        }
        item.setIdItem(nomorItemBerikutnya++);
        item.hitungSubtotal();
        daftarItem.add(item);
        hitungTotal();
    }

    public void hapusItem() {
        if (!daftarItem.isEmpty()) {
            daftarItem.remove(daftarItem.size() - 1);
            hitungTotal();
        }
    }

    public void hapusItem(ItemKeranjang item) {
        if (daftarItem.remove(item)) {
            hitungTotal();
        }
    }

    public void hapusItem(int idItem) {
        if (daftarItem.removeIf(item -> item.getIdItem() == idItem)) {
            hitungTotal();
        }
    }

    public void ubahJumlah(ItemKeranjang item, int jumlah) {
        if (item != null && daftarItem.contains(item)) {
            item.ubahJumlah(jumlah);
            hitungTotal();
        }
    }

    public void ubahJumlah(int idItem, int jumlah) {
        for (ItemKeranjang item : daftarItem) {
            if (item.getIdItem() == idItem) {
                item.ubahJumlah(jumlah);
                hitungTotal();
                return;
            }
        }
    }

    public double hitungTotal() {
        double total = 0;
        for (ItemKeranjang item : daftarItem) {
            total += item.hitungSubtotal();
        }
        totalHarga = total;
        return totalHarga;
    }

    public void kosongkanKeranjang() {
        daftarItem.clear();
        totalHarga = 0;
        nomorItemBerikutnya = 1;
    }

    public int jumlahItem() {
        int jumlah = 0;
        for (ItemKeranjang item : daftarItem) {
            jumlah += item.getJumlah();
        }
        return jumlah;
    }

    public int jumlahUntukBuketJadi(int idBuket) {
        int jumlah = 0;
        for (ItemKeranjang item : daftarItem) {
            if (ItemKeranjang.JENIS_BUKET_JADI.equals(item.getJenisItem())
                    && item.getIdReferensi() == idBuket) {
                jumlah += item.getJumlah();
            }
        }
        return jumlah;
    }

    public boolean isEmpty() {
        return daftarItem.isEmpty();
    }

    public int getIdKeranjang() {
        return idKeranjang;
    }

    public void setIdKeranjang(int idKeranjang) {
        this.idKeranjang = idKeranjang;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public List<ItemKeranjang> getDaftarItem() {
        return daftarItem;
    }
}

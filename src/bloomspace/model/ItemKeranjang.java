package bloomspace.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Satu item yang ada di dalam keranjang belanja customer.
 * Menyimpan nama item (buket jadi atau custom), jumlah, harga satuan, subtotal,
 * serta rincian tambahan seperti wrapping, kartu ucapan, dan komposisi bunga custom.
 */
public class ItemKeranjang {

    public static final String JENIS_BUKET_JADI = "BUKET_JADI";
    public static final String JENIS_CUSTOM = "CUSTOM";

    private int idItem;
    private int jumlah;
    private double hargaSatuan;
    private double subtotal;

    private String jenisItem;
    private String namaItem;
    private String keterangan;
    private String fotoPath;
    private int idReferensi;
    private int stokTersedia;
    private double biayaPembungkus;
    private double biayaAksesoris;
    private final List<DetailPemilihanBunga> detailBunga = new ArrayList<>();

    public ItemKeranjang() {
    }

    public ItemKeranjang(int idItem, int jumlah, double hargaSatuan, double subtotal) {
        this.idItem = idItem;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = subtotal;
    }

    public static ItemKeranjang dariBuketJadi(BuketJadi buket, int jumlah) {
        if (buket == null) {
            throw new IllegalArgumentException("Buket tidak boleh null.");
        }
        ItemKeranjang item = new ItemKeranjang();
        int stok = Math.max(0, buket.cekStok());
        int jumlahValid = Math.max(1, Math.min(jumlah, Math.max(1, stok)));
        item.jenisItem = JENIS_BUKET_JADI;
        item.idReferensi = buket.getIdBuket();
        item.namaItem = buket.getNamaBuket();
        item.keterangan = buket.getDeskripsi();
        item.hargaSatuan = buket.getHarga();
        item.jumlah = jumlahValid;
        item.stokTersedia = stok;
        item.biayaPembungkus = 0;
        item.biayaAksesoris = 0;
        item.hitungSubtotal();
        return item;
    }

    public static ItemKeranjang dariBuketCustom(BuketCustom custom) {
        if (custom == null || custom.getDetailBunga().isEmpty()) {
            throw new IllegalArgumentException("Buket custom belum memiliki bunga yang dipilih.");
        }
        ItemKeranjang item = new ItemKeranjang();
        double total = custom.hitungHarga();
        if (total <= 0) {
            throw new IllegalArgumentException("Total harga buket custom belum valid.");
        }

        int maksimal = 99;
        StringBuilder ringkasan = new StringBuilder();
        for (DetailPemilihanBunga detail : custom.getDetailBunga()) {
            Bunga bunga = detail.getBunga();
            if (bunga == null || detail.getJumlahTangkai() <= 0) {
                continue;
            }
            item.detailBunga.add(new DetailPemilihanBunga(bunga, detail.getJumlahTangkai()));
            maksimal = Math.min(maksimal, bunga.cekStok() / detail.getJumlahTangkai());
            if (ringkasan.length() > 0) {
                ringkasan.append(", ");
            }
            ringkasan.append(bunga.getTipeBunga()).append(" ").append(bunga.getWarnaBunga())
                    .append(" x").append(detail.getJumlahTangkai());
        }
        if (custom.getPembungkus() != null) {
            maksimal = Math.min(maksimal, custom.getPembungkus().cekStok());
            ringkasan.append(" | Wrapping: ").append(custom.getPembungkus().getJenisPembungkus());
            if (custom.getWarnaPembungkus() != null) {
                ringkasan.append(" ").append(custom.getWarnaPembungkus().getNamaWarna());
            }
        }
        if (custom.getAksesoris() != null) {
            maksimal = Math.min(maksimal, custom.getAksesoris().cekStok());
            ringkasan.append(" | Kartu: ").append(custom.getAksesoris().getNamaAksesoris());
        }
        ringkasan.append(" | Ukuran: ").append(custom.getUkuran());
        if (custom.getCatatan() != null && !custom.getCatatan().isBlank()) {
            ringkasan.append(" | Pesan: ").append(custom.getCatatan());
        }

        item.jenisItem = JENIS_CUSTOM;
        item.idReferensi = 0;
        item.namaItem = custom.getNamaBuket() == null || custom.getNamaBuket().isBlank()
                ? "Custom Bouquet" : custom.getNamaBuket();
        item.keterangan = ringkasan.toString();
        item.hargaSatuan = total;
        item.jumlah = 1;
        item.stokTersedia = Math.max(1, Math.min(maksimal, 20));
        item.biayaPembungkus = custom.getPembungkus() == null ? 0 : custom.getPembungkus().getHarga();
        item.biayaAksesoris = custom.getAksesoris() == null ? 0 : custom.getAksesoris().hitungHarga();
        item.hitungSubtotal();
        return item;
    }

    public double hitungSubtotal() {
        subtotal = hargaSatuan * jumlah;
        return subtotal;
    }

    public void ubahJumlah(int jumlahBaru) {
        int jumlahValid = Math.max(1, jumlahBaru);
        if (stokTersedia > 0 && jumlahValid > stokTersedia) {
            jumlahValid = stokTersedia;
        }
        this.jumlah = jumlahValid;
        hitungSubtotal();
    }

    public int getIdItem() {
        return idItem;
    }

    public void setIdItem(int idItem) {
        this.idItem = idItem;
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

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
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

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public String getFotoPath() {
        return fotoPath;
    }

    public void setFotoPath(String fotoPath) {
        this.fotoPath = fotoPath;
    }

    public int getIdReferensi() {
        return idReferensi;
    }

    public void setIdReferensi(int idReferensi) {
        this.idReferensi = idReferensi;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    public void setStokTersedia(int stokTersedia) {
        this.stokTersedia = stokTersedia;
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

    public List<DetailPemilihanBunga> getDetailBunga() {
        return detailBunga;
    }

    public boolean isCustom() {
        return JENIS_CUSTOM.equals(jenisItem);
    }
}

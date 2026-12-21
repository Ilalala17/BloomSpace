package bloomspace.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Rancangan buket custom yang dibuat customer dari bunga, pembungkus,
 * warna pembungkus, ukuran, dan aksesoris (kartu ucapan) pilihan.
 * hitungHarga() menjumlahkan harga bunga per tangkai, pembungkus, dan aksesoris.
 */
public class BuketCustom {

    private int idBuketCustom;
    private String namaBuket;
    private double totalHarga;
    private String catatan;

    private final List<DetailPemilihanBunga> detailBunga = new ArrayList<>();
    private Pembungkus pembungkus;
    private WarnaPembungkus warnaPembungkus;
    private Aksesoris aksesoris;
    private String ukuran;

    public BuketCustom() {
        this.namaBuket = "Custom Bouquet";
        this.catatan = "";
        this.ukuran = "Sedang";
    }

    public BuketCustom(int idBuketCustom, String namaBuket) {
        this.idBuketCustom = idBuketCustom;
        this.namaBuket = namaBuket;
        this.catatan = "";
        this.ukuran = "Sedang";
    }

    public int getIdBuketCustom() {
        return idBuketCustom;
    }

    public void setIdBuketCustom(int idBuketCustom) {
        this.idBuketCustom = idBuketCustom;
    }

    public String getNamaBuket() {
        return namaBuket;
    }

    public void setNamaBuket(String namaBuket) {
        this.namaBuket = namaBuket;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public String getUkuran() {
        return ukuran;
    }

    public void setUkuran(String ukuran) {
        this.ukuran = ukuran;
    }

    public List<DetailPemilihanBunga> getDetailBunga() {
        return detailBunga;
    }

    public Pembungkus getPembungkus() {
        return pembungkus;
    }

    public WarnaPembungkus getWarnaPembungkus() {
        return warnaPembungkus;
    }

    public void setWarnaPembungkus(WarnaPembungkus warnaPembungkus) {
        this.warnaPembungkus = warnaPembungkus;
    }

    public Aksesoris getAksesoris() {
        return aksesoris;
    }

    public void pilihBunga() {
        if (detailBunga.isEmpty()) {
            System.out.println("Belum ada bunga yang dipilih.");
            return;
        }
        for (DetailPemilihanBunga detail : detailBunga) {
            Bunga bunga = detail.getBunga();
            if (bunga != null) {
                bunga.tampilkanBunga();
                System.out.println("  Jumlah: " + detail.getJumlahTangkai() + " tangkai");
            }
        }
    }

    public void pilihBunga(Bunga bunga, int jumlahTangkai) {
        if (bunga == null || bunga.cekStok() <= 0 || jumlahTangkai <= 0) {
            return;
        }
        int jumlahValid = Math.min(jumlahTangkai, bunga.cekStok());
        for (DetailPemilihanBunga detail : detailBunga) {
            if (detail.getBunga() != null
                    && detail.getBunga().getIdBunga() == bunga.getIdBunga()) {
                detail.setJumlahTangkai(jumlahValid);
                return;
            }
        }
        detailBunga.add(new DetailPemilihanBunga(bunga, jumlahValid));
    }

    public void kosongkanPilihanBunga() {
        detailBunga.clear();
    }

    public void pilihPembungkus() {
        if (pembungkus != null) {
            pembungkus.tampilkanPembungkus();
        } else {
            System.out.println("Belum ada pembungkus yang dipilih.");
        }
    }

    public void pilihPembungkus(Pembungkus pembungkus) {
        if (pembungkus != null && pembungkus.cekStok() > 0) {
            this.pembungkus = pembungkus;
        }
    }

    public void pilihAksesoris() {
        if (aksesoris != null) {
            aksesoris.tampilkanAksesoris();
        } else {
            System.out.println("Belum ada aksesoris yang dipilih.");
        }
    }

    public void pilihAksesoris(Aksesoris aksesoris) {
        if (aksesoris != null && aksesoris.cekStok() > 0) {
            this.aksesoris = aksesoris;
        }
    }

    public double hitungHarga() {
        double total = 0;
        for (DetailPemilihanBunga detail : detailBunga) {
            if (detail.getBunga() != null && detail.getJumlahTangkai() > 0) {
                total += detail.getBunga().hitungHarga() * detail.getJumlahTangkai();
            }
        }
        if (pembungkus != null) {
            total += pembungkus.getHarga();
        }
        if (aksesoris != null) {
            total += aksesoris.hitungHarga();
        }
        this.totalHarga = total;
        return total;
    }
}

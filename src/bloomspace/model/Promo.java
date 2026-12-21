package bloomspace.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Data promo diskon yang sedang atau akan berlaku.
 * Sesuai kolom pada tabel `promo` di database/bloomspace.sql.
 * Dipakai untuk countdown Thread, pengelolaan admin, dan perhitungan diskon.
 */
public class Promo {

    private int idPromo;
    private Integer idAdmin;
    private String kodePromo;
    private String namaPromo;
    private String jenisDiskon; // "persen" atau "nominal"
    private double nilaiDiskon;
    private double minPembelian;
    private Double maksDiskon;
    private Integer kuota;
    private LocalDateTime tanggalMulai;
    private LocalDateTime tanggalSelesai;
    private String statusPromo; // "aktif", "nonaktif", atau "habis"

    public Promo() {
        this.jenisDiskon = "persen";
        this.statusPromo = "aktif";
    }

    public Promo(int idPromo, String kodePromo, String namaPromo, String jenisDiskon,
                 double nilaiDiskon, double minPembelian, Double maksDiskon, Integer kuota,
                 LocalDateTime tanggalMulai, LocalDateTime tanggalSelesai, String statusPromo) {
        this.idPromo = idPromo;
        this.kodePromo = kodePromo;
        this.namaPromo = namaPromo;
        this.jenisDiskon = jenisDiskon;
        this.nilaiDiskon = nilaiDiskon;
        this.minPembelian = minPembelian;
        this.maksDiskon = maksDiskon;
        this.kuota = kuota;
        this.tanggalMulai = tanggalMulai;
        this.tanggalSelesai = tanggalSelesai;
        this.statusPromo = statusPromo;
    }

    /** Menghitung sisa detik menuju tanggalSelesai (0 jika sudah lewat). */
    public long getSisaDetik() {
        if (tanggalSelesai == null) {
            return 0;
        }
        long detik = Duration.between(LocalDateTime.now(), tanggalSelesai).getSeconds();
        return Math.max(0, detik);
    }

    /** Bernilai true jika status sudah habis atau waktu berakhir telah lewat. */
    public boolean isHabis() {
        if ("habis".equalsIgnoreCase(statusPromo)) {
            return true;
        }
        return tanggalSelesai != null && !tanggalSelesai.isAfter(LocalDateTime.now());
    }

    /** Bernilai true jika promo aktif dan sedang berada dalam periode berlaku. */
    public boolean isAktifSekarang() {
        if (!"aktif".equalsIgnoreCase(statusPromo)) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        boolean mulaiOk = tanggalMulai == null || !now.isBefore(tanggalMulai);
        boolean selesaiOk = tanggalSelesai == null || now.isBefore(tanggalSelesai);
        boolean kuotaOk = kuota == null || kuota > 0;
        return mulaiOk && selesaiOk && kuotaOk;
    }

    /** Label status yang ramah tampilan UI ("Aktif", "Promo Habis", "Nonaktif"). */
    public String getLabelStatus() {
        if (isHabis()) {
            return "Promo Habis";
        }
        if ("nonaktif".equalsIgnoreCase(statusPromo)) {
            return "Nonaktif";
        }
        return "Aktif";
    }

    /** Menghitung nominal potongan berdasarkan subtotal belanja. */
    public double hitungDiskon(double subtotal) {
        if (!isAktifSekarang() || subtotal < minPembelian) {
            return 0;
        }
        double potongan;
        if ("nominal".equalsIgnoreCase(jenisDiskon)) {
            potongan = nilaiDiskon;
        } else {
            potongan = subtotal * (nilaiDiskon / 100.0);
        }
        if (maksDiskon != null && maksDiskon > 0 && potongan > maksDiskon) {
            potongan = maksDiskon;
        }
        return Math.min(potongan, subtotal);
    }

    public int getIdPromo() {
        return idPromo;
    }

    public void setIdPromo(int idPromo) {
        this.idPromo = idPromo;
    }

    public Integer getIdAdmin() {
        return idAdmin;
    }

    public void setIdAdmin(Integer idAdmin) {
        this.idAdmin = idAdmin;
    }

    public String getKodePromo() {
        return kodePromo;
    }

    public void setKodePromo(String kodePromo) {
        this.kodePromo = kodePromo;
    }

    public String getNamaPromo() {
        return namaPromo;
    }

    public void setNamaPromo(String namaPromo) {
        this.namaPromo = namaPromo;
    }

    public String getJenisDiskon() {
        return jenisDiskon;
    }

    public void setJenisDiskon(String jenisDiskon) {
        this.jenisDiskon = jenisDiskon;
    }

    public double getNilaiDiskon() {
        return nilaiDiskon;
    }

    public void setNilaiDiskon(double nilaiDiskon) {
        this.nilaiDiskon = nilaiDiskon;
    }

    public double getMinPembelian() {
        return minPembelian;
    }

    public void setMinPembelian(double minPembelian) {
        this.minPembelian = minPembelian;
    }

    public Double getMaksDiskon() {
        return maksDiskon;
    }

    public void setMaksDiskon(Double maksDiskon) {
        this.maksDiskon = maksDiskon;
    }

    public Integer getKuota() {
        return kuota;
    }

    public void setKuota(Integer kuota) {
        this.kuota = kuota;
    }

    public LocalDateTime getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(LocalDateTime tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public LocalDateTime getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(LocalDateTime tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public String getStatusPromo() {
        return statusPromo;
    }

    public void setStatusPromo(String statusPromo) {
        this.statusPromo = statusPromo;
    }
}

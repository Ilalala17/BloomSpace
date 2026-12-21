package bloomspace.model;

import java.time.LocalDateTime;

/**
 * Catatan riwayat perubahan status pesanan.
 * Sesuai tabel `riwayat_pesanan` pada database/bloomspace.sql.
 * Ditampilkan sebagai timeline pada DetailPesananFrame (Admin) dan TrackOrderFrame (Customer).
 */
public class RiwayatStatusPesanan {

    private int idRiwayat;
    private int idPesanan;
    private String statusSebelumnya;
    private String statusTerbaru;
    private String kodePromoSnapshot;
    private double potonganPromo;
    private double totalAkhir;
    private LocalDateTime waktuPerubahan;
    private String keterangan;

    public RiwayatStatusPesanan() {
    }

    public RiwayatStatusPesanan(int idPesanan, String statusSebelumnya, String statusTerbaru,
                                double totalAkhir, String keterangan) {
        this.idPesanan = idPesanan;
        this.statusSebelumnya = statusSebelumnya;
        this.statusTerbaru = statusTerbaru;
        this.totalAkhir = totalAkhir;
        this.waktuPerubahan = LocalDateTime.now();
        this.keterangan = keterangan;
    }

    public int getIdRiwayat() {
        return idRiwayat;
    }

    public void setIdRiwayat(int idRiwayat) {
        this.idRiwayat = idRiwayat;
    }

    public int getIdPesanan() {
        return idPesanan;
    }

    public void setIdPesanan(int idPesanan) {
        this.idPesanan = idPesanan;
    }

    public String getStatusSebelumnya() {
        return statusSebelumnya;
    }

    public void setStatusSebelumnya(String statusSebelumnya) {
        this.statusSebelumnya = statusSebelumnya;
    }

    public String getStatusTerbaru() {
        return statusTerbaru;
    }

    public void setStatusTerbaru(String statusTerbaru) {
        this.statusTerbaru = statusTerbaru;
    }

    public String getKodePromoSnapshot() {
        return kodePromoSnapshot;
    }

    public void setKodePromoSnapshot(String kodePromoSnapshot) {
        this.kodePromoSnapshot = kodePromoSnapshot;
    }

    public double getPotonganPromo() {
        return potonganPromo;
    }

    public void setPotonganPromo(double potonganPromo) {
        this.potonganPromo = potonganPromo;
    }

    public double getTotalAkhir() {
        return totalAkhir;
    }

    public void setTotalAkhir(double totalAkhir) {
        this.totalAkhir = totalAkhir;
    }

    public LocalDateTime getWaktuPerubahan() {
        return waktuPerubahan;
    }

    public void setWaktuPerubahan(LocalDateTime waktuPerubahan) {
        this.waktuPerubahan = waktuPerubahan;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}

package bloomspace.util;

import bloomspace.dao.PesananDAO.RingkasanPesanan;
import bloomspace.model.Pesanan;
import bloomspace.model.RiwayatStatusPesanan;
import bloomspace.model.StatusPesanan;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Penyimpanan pesanan & riwayat sementara di memori saat MySQL belum aktif.
 * Dibagi bersama antara KelolaPesananFrame, DetailPesananFrame, DashboardAdminFrame,
 * dan TrackOrderFrame sehingga perubahan status oleh Admin langsung terlihat Customer.
 */
public final class PesananDemoStore {

    private static final List<RingkasanPesanan> ORDERS = new ArrayList<>();
    private static final Map<Integer, List<RiwayatStatusPesanan>> RIWAYAT = new HashMap<>();

    static {
        LocalDateTime now = LocalDateTime.now();

        Pesanan p1 = new Pesanan();
        p1.setIdPesanan(1001);
        p1.setKategoriPesanan("Buket Jadi");
        p1.setTanggalPesanan(new Date(System.currentTimeMillis() - 7200_000L));
        p1.setTotalHarga(185000);
        p1.setStatusPesanan(StatusPesanan.DIPROSES.keDatabase());
        p1.setMetodePembayaran("Transfer Bank");
        p1.setCatatan("Kartu ucapan: Selamat ulang tahun ya!");
        ORDERS.add(new RingkasanPesanan(p1, "Salsa", "081234567890", "salsa@bloomspace.com"));

        List<RiwayatStatusPesanan> r1 = new ArrayList<>();
        RiwayatStatusPesanan r1a = new RiwayatStatusPesanan(1001, null, "menunggu", 185000, "Pesanan berhasil dibuat oleh pelanggan.");
        r1a.setWaktuPerubahan(now.minusHours(2));
        RiwayatStatusPesanan r1b = new RiwayatStatusPesanan(1001, "menunggu", "diverifikasi", 185000, "Pembayaran telah diverifikasi oleh admin florist.");
        r1b.setWaktuPerubahan(now.minusHours(1).minusMinutes(25));
        RiwayatStatusPesanan r1c = new RiwayatStatusPesanan(1001, "diverifikasi", "diproses", 185000, "Florist sedang merangkai buket Pink Rose Romance.");
        r1c.setWaktuPerubahan(now.minusMinutes(30));
        r1.add(r1a);
        r1.add(r1b);
        r1.add(r1c);
        RIWAYAT.put(1001, r1);

        Pesanan p2 = new Pesanan();
        p2.setIdPesanan(1002);
        p2.setKategoriPesanan("Custom Bouquet");
        p2.setTanggalPesanan(new Date(System.currentTimeMillis() - 3600_000L));
        p2.setTotalHarga(260000);
        p2.setStatusPesanan(StatusPesanan.MENUNGGU.keDatabase());
        p2.setMetodePembayaran("QRIS");
        p2.setCatatan("Wrapping soft pink pita satin putih.");
        ORDERS.add(new RingkasanPesanan(p2, "Nadia", "082198765432", "nadia@mail.com"));

        List<RiwayatStatusPesanan> r2 = new ArrayList<>();
        RiwayatStatusPesanan r2a = new RiwayatStatusPesanan(1002, null, "menunggu", 260000, "Pesanan berhasil dibuat oleh pelanggan.");
        r2a.setWaktuPerubahan(now.minusHours(1));
        r2.add(r2a);
        RIWAYAT.put(1002, r2);

        Pesanan p3 = new Pesanan();
        p3.setIdPesanan(1003);
        p3.setKategoriPesanan("Buket Jadi");
        p3.setTanggalPesanan(new Date(System.currentTimeMillis() - 86400_000L));
        p3.setTotalHarga(215000);
        p3.setStatusPesanan(StatusPesanan.SELESAI.keDatabase());
        p3.setMetodePembayaran("E-Wallet");
        p3.setCatatan("Ambil di toko jam 15.00.");
        ORDERS.add(new RingkasanPesanan(p3, "Rani", "085711223344", "rani@mail.com"));

        List<RiwayatStatusPesanan> r3 = new ArrayList<>();
        RiwayatStatusPesanan r3a = new RiwayatStatusPesanan(1003, null, "menunggu", 215000, "Pesanan berhasil dibuat oleh pelanggan.");
        r3a.setWaktuPerubahan(now.minusDays(1));
        RiwayatStatusPesanan r3b = new RiwayatStatusPesanan(1003, "menunggu", "selesai", 215000, "Buket sudah diambil oleh pelanggan.");
        r3b.setWaktuPerubahan(now.minusHours(18));
        r3.add(r3a);
        r3.add(r3b);
        RIWAYAT.put(1003, r3);
    }

    private PesananDemoStore() {
    }

    public static synchronized List<RingkasanPesanan> getAll(String filterStatus) {
        List<RingkasanPesanan> hasil = new ArrayList<>();
        boolean semua = filterStatus == null || filterStatus.isBlank() || "semua".equalsIgnoreCase(filterStatus);
        for (RingkasanPesanan rp : ORDERS) {
            if (semua || filterStatus.equalsIgnoreCase(rp.getPesanan().getStatusPesanan())) {
                hasil.add(rp);
            }
        }
        return hasil;
    }

    public static synchronized RingkasanPesanan findForTrack(int idPesanan, String noHp) {
        for (RingkasanPesanan rp : ORDERS) {
            if (rp.getPesanan().getIdPesanan() == idPesanan
                    && rp.getNoHp().trim().equalsIgnoreCase(noHp != null ? noHp.trim() : "")) {
                return rp;
            }
        }
        return null;
    }

    public static synchronized List<RiwayatStatusPesanan> getRiwayat(int idPesanan) {
        return new ArrayList<>(RIWAYAT.getOrDefault(idPesanan, new ArrayList<>()));
    }

    public static synchronized void updateStatus(int idPesanan, StatusPesanan statusBaru, String keterangan) {
        for (RingkasanPesanan rp : ORDERS) {
            Pesanan p = rp.getPesanan();
            if (p.getIdPesanan() == idPesanan) {
                String lama = p.getStatusPesanan();
                String baru = statusBaru.keDatabase();
                p.setStatusPesanan(baru);
                RiwayatStatusPesanan r = new RiwayatStatusPesanan(idPesanan, lama, baru, p.getTotalHarga(), keterangan);
                r.setWaktuPerubahan(LocalDateTime.now());
                RIWAYAT.computeIfAbsent(idPesanan, k -> new ArrayList<>()).add(r);
                return;
            }
        }
    }
}

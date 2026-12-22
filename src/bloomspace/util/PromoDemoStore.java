package bloomspace.util;

import bloomspace.model.Promo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Penyimpanan promo sementara di memori saat MySQL belum aktif.
 * Dibagi bersama antara KelolaPromoFrame (Admin) dan MenuUtamaFrame (Customer)
 * agar promo baru atau status "Promo Habis" langsung sinkron saat demo.
 */
public final class PromoDemoStore {

    private static final List<Promo> LIST = new ArrayList<>();
    private static int nextId = 10;

    static {
        LocalDateTime now = LocalDateTime.now();
        LIST.add(new Promo(1, "BLOOM15", "Promo Musim Bunga", "persen", 15, 100000, 50000.0, 25,
                now.minusHours(1), now.plusHours(2).plusMinutes(15), "aktif"));
        LIST.add(new Promo(2, "HEMAT25K", "Potongan Buket Custom", "nominal", 25000, 200000, null, 10,
                now.minusMinutes(10), now.plusSeconds(35), "aktif"));
        LIST.add(new Promo(3, "WISUDA10", "Promo Wisuda Lalu", "persen", 10, 150000, 30000.0, 0,
                now.minusDays(5), now.minusDays(1), "habis"));
    }

    private PromoDemoStore() {
    }

    public static synchronized List<Promo> getAll() {
        return LIST;
    }

    public static synchronized Promo findAktif() {
        Promo terbaik = null;
        for (Promo p : LIST) {
            if ("aktif".equalsIgnoreCase(p.getStatusPromo()) && !p.isHabis()) {
                if (terbaik == null || p.getSisaDetik() < terbaik.getSisaDetik()) {
                    terbaik = p;
                }
            }
        }
        return terbaik;
    }

    public static synchronized int nextId() {
        return nextId++;
    }

    public static synchronized void tandaiHabis(int idPromo) {
        for (Promo p : LIST) {
            if (p.getIdPromo() == idPromo) {
                p.setStatusPromo("habis");
                return;
            }
        }
    }
}

package bloomspace.util;

import bloomspace.model.PengajuanChat;
import bloomspace.model.PesanChat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Penyimpanan chat sementara di memori saat MySQL belum aktif.
 * Dibagi bersama antara ChatAdminFrame (Customer) dan KelolaChatFrame (Admin)
 * sehingga simulasi kirim/balas pesan tetap saling terhubung secara real-time.
 */
public final class ChatDemoStore {

    private static final List<PengajuanChat> SESSIONS = new ArrayList<>();
    private static int nextChatId = 2;
    private static int nextPesanId = 3;

    static {
        PengajuanChat c1 = new PengajuanChat(
                1, 1, "Salsa",
                "Konsultasi Buket Wisuda Pastel",
                "Rencana ambil hari Sabtu pagi, bisa tambah kartu ucapan?",
                "dibalas",
                LocalDateTime.now().minusHours(2)
        );
        c1.getWarnaDiminta().add("Soft Pink");
        c1.getWarnaDiminta().add("Krem");
        c1.getBungaDiminta().add("Mawar Pink (5 tangkai)");
        c1.getBungaDiminta().add("Tulip Pink (3 tangkai)");
        c1.getDaftarPesan().add(new PesanChat(1, 1,
                "Halo kak, mau tanya buket wisuda nuansa soft pink bisa pakai mawar & tulip?",
                "user", LocalDateTime.now().minusHours(2), true));
        c1.getDaftarPesan().add(new PesanChat(2, 1,
                "Halo Salsa! Bisa banget kak, mawar pink & tulip pink sedang segar dan tersedia. Mau dibungkus kertas korea krem?",
                "admin", LocalDateTime.now().minusHours(1).minusMinutes(40), false));
        SESSIONS.add(c1);
    }

    private ChatDemoStore() {
    }

    public static synchronized List<PengajuanChat> getAll() {
        return new ArrayList<>(SESSIONS);
    }

    public static synchronized List<PengajuanChat> getByUser(String namaUser) {
        List<PengajuanChat> res = new ArrayList<>();
        for (PengajuanChat c : SESSIONS) {
            if (namaUser == null || c.getNamaUser().equalsIgnoreCase(namaUser)) {
                res.add(c);
            }
        }
        return res;
    }

    public static synchronized PengajuanChat tambahPengajuan(String namaUser, String topik, String catatan,
                                                             List<String> warna, List<String> bunga,
                                                             String pesanAwal) {
        PengajuanChat c = new PengajuanChat(nextChatId++, 1, namaUser, topik, catatan, "baru", LocalDateTime.now());
        if (warna != null) {
            c.getWarnaDiminta().addAll(warna);
        }
        if (bunga != null) {
            c.getBungaDiminta().addAll(bunga);
        }
        if (pesanAwal != null && !pesanAwal.isBlank()) {
            c.getDaftarPesan().add(new PesanChat(nextPesanId++, c.getIdChat(), pesanAwal.trim(),
                    "user", LocalDateTime.now(), false));
        }
        SESSIONS.add(0, c);
        return c;
    }

    public static synchronized void kirimPesan(int idChat, String isi, String tipePengirim) {
        for (PengajuanChat c : SESSIONS) {
            if (c.getIdChat() == idChat) {
                c.getDaftarPesan().add(new PesanChat(nextPesanId++, idChat, isi.trim(),
                        tipePengirim, LocalDateTime.now(), false));
                c.setStatusChat("admin".equalsIgnoreCase(tipePengirim) ? "dibalas" : "baru");
                return;
            }
        }
    }

    public static synchronized void ubahStatus(int idChat, String statusBaru) {
        for (PengajuanChat c : SESSIONS) {
            if (c.getIdChat() == idChat) {
                c.setStatusChat(statusBaru);
                return;
            }
        }
    }
}

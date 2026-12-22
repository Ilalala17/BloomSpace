package bloomspace.dao;

import bloomspace.model.PengajuanChat;
import bloomspace.model.PesanChat;
import bloomspace.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DAO lengkap untuk fitur Chat Admin sesuai ERD:
 * `pengajuan_chat`, `pesan_chat`, `meminta_warna`, dan `meminta_bunga`.
 */
public class ChatDAO {

    /**
     * Membuat sesi pengajuan chat baru beserta request warna, request bunga,
     * dan pesan pembuka dalam satu transaksi JDBC.
     */
    public int buatPengajuan(int idUser, String topik, String catatan,
                             List<Integer> listIdWarna,
                             Map<Integer, Integer> mapBungaJumlah,
                             String pesanAwal) throws SQLException {
        try (Connection conn = KoneksiDatabase.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                int idChat;
                String sqlChat = "INSERT INTO pengajuan_chat "
                        + "(id_user, topik_chat, tanggal_pengajuan, catatan_tambahan, status_chat) "
                        + "VALUES (?, ?, ?, ?, 'baru')";
                try (PreparedStatement ps = conn.prepareStatement(sqlChat, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idUser);
                    ps.setString(2, topik);
                    ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
                    ps.setString(4, catatan);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mendapatkan id_chat.");
                        }
                        idChat = keys.getInt(1);
                    }
                }

                if (listIdWarna != null && !listIdWarna.isEmpty()) {
                    String sqlW = "INSERT INTO meminta_warna (id_chat, id_warna) VALUES (?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlW)) {
                        for (Integer idWarna : listIdWarna) {
                            ps.setInt(1, idChat);
                            ps.setInt(2, idWarna);
                            ps.executeUpdate();
                        }
                    }
                }

                if (mapBungaJumlah != null && !mapBungaJumlah.isEmpty()) {
                    String sqlB = "INSERT INTO meminta_bunga (id_chat, id_bunga, jumlah_diminta) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlB)) {
                        for (Map.Entry<Integer, Integer> entry : mapBungaJumlah.entrySet()) {
                            if (entry.getValue() != null && entry.getValue() > 0) {
                                ps.setInt(1, idChat);
                                ps.setInt(2, entry.getKey());
                                ps.setInt(3, entry.getValue());
                                ps.executeUpdate();
                            }
                        }
                    }
                }

                if (pesanAwal != null && !pesanAwal.isBlank()) {
                    String sqlP = "INSERT INTO pesan_chat "
                            + "(id_chat, isi_pesan, tipe_pengirim, waktu_kirim, status_baca) "
                            + "VALUES (?, ?, 'user', ?, 0)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlP)) {
                        ps.setInt(1, idChat);
                        ps.setString(2, pesanAwal.trim());
                        ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
                        ps.executeUpdate();
                    }
                }

                conn.commit();
                return idChat;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitAwal);
            }
        }
    }

    /** Mengambil semua sesi chat untuk halaman Admin. */
    public List<PengajuanChat> getSemuaPengajuan() throws SQLException {
        List<PengajuanChat> list = new ArrayList<>();
        String sql = "SELECT c.id_chat, c.id_user, c.id_admin, c.topik_chat, c.tanggal_pengajuan, "
                + "c.catatan_tambahan, c.status_chat, u.nama_user, "
                + "(SELECT COUNT(*) FROM pesan_chat m WHERE m.id_chat = c.id_chat "
                + " AND m.tipe_pengirim = 'user' AND m.status_baca = 0) AS unread "
                + "FROM pengajuan_chat c "
                + "JOIN user u ON u.id_user = c.id_user "
                + "ORDER BY c.tanggal_pengajuan DESC, c.id_chat DESC";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PengajuanChat c = mapPengajuan(rs);
                c.getWarnaDiminta().addAll(getWarnaDiminta(conn, c.getIdChat()));
                c.getBungaDiminta().addAll(getBungaDiminta(conn, c.getIdChat()));
                list.add(c);
            }
        }
        return list;
    }

    /** Mengambil semua sesi chat milik seorang user. */
    public List<PengajuanChat> getPengajuanByUser(int idUser) throws SQLException {
        List<PengajuanChat> list = new ArrayList<>();
        String sql = "SELECT c.id_chat, c.id_user, c.id_admin, c.topik_chat, c.tanggal_pengajuan, "
                + "c.catatan_tambahan, c.status_chat, u.nama_user, "
                + "(SELECT COUNT(*) FROM pesan_chat m WHERE m.id_chat = c.id_chat "
                + " AND m.tipe_pengirim = 'admin' AND m.status_baca = 0) AS unread "
                + "FROM pengajuan_chat c "
                + "JOIN user u ON u.id_user = c.id_user "
                + "WHERE c.id_user = ? "
                + "ORDER BY c.tanggal_pengajuan DESC, c.id_chat DESC";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PengajuanChat c = mapPengajuan(rs);
                    c.getWarnaDiminta().addAll(getWarnaDiminta(conn, c.getIdChat()));
                    c.getBungaDiminta().addAll(getBungaDiminta(conn, c.getIdChat()));
                    list.add(c);
                }
            }
        }
        return list;
    }

    public List<PesanChat> getPesanByChat(int idChat) throws SQLException {
        List<PesanChat> list = new ArrayList<>();
        String sql = "SELECT id_pesan_chat, id_chat, isi_pesan, tipe_pengirim, waktu_kirim, status_baca "
                + "FROM pesan_chat WHERE id_chat = ? ORDER BY waktu_kirim ASC, id_pesan_chat ASC";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idChat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("waktu_kirim");
                    list.add(new PesanChat(
                            rs.getInt("id_pesan_chat"),
                            rs.getInt("id_chat"),
                            rs.getString("isi_pesan"),
                            rs.getString("tipe_pengirim"),
                            ts != null ? ts.toLocalDateTime() : LocalDateTime.now(),
                            rs.getInt("status_baca") == 1
                    ));
                }
            }
        }
        return list;
    }

    public void kirimPesan(int idChat, String isiPesan, String tipePengirim, Integer idAdmin) throws SQLException {
        try (Connection conn = KoneksiDatabase.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String sqlP = "INSERT INTO pesan_chat "
                        + "(id_chat, isi_pesan, tipe_pengirim, waktu_kirim, status_baca) "
                        + "VALUES (?, ?, ?, ?, 0)";
                try (PreparedStatement ps = conn.prepareStatement(sqlP)) {
                    ps.setInt(1, idChat);
                    ps.setString(2, isiPesan.trim());
                    ps.setString(3, tipePengirim);
                    ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                    ps.executeUpdate();
                }

                String statusBaru = "admin".equalsIgnoreCase(tipePengirim) ? "dibalas" : "baru";
                String sqlUpd = "UPDATE pengajuan_chat SET status_chat = ?, "
                        + "id_admin = COALESCE(?, id_admin) WHERE id_chat = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlUpd)) {
                    ps.setString(1, statusBaru);
                    if (idAdmin == null) {
                        ps.setNull(2, Types.INTEGER);
                    } else {
                        ps.setInt(2, idAdmin);
                    }
                    ps.setInt(3, idChat);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitAwal);
            }
        }
    }

    public void tandaiDibaca(int idChat, String tipePengirimLawan) throws SQLException {
        String sql = "UPDATE pesan_chat SET status_baca = 1 "
                + "WHERE id_chat = ? AND tipe_pengirim = ? AND status_baca = 0";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idChat);
            ps.setString(2, tipePengirimLawan);
            ps.executeUpdate();
        }
    }

    public void ubahStatusChat(int idChat, String statusBaru) throws SQLException {
        String sql = "UPDATE pengajuan_chat SET status_chat = ? WHERE id_chat = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, idChat);
            ps.executeUpdate();
        }
    }

    private List<String> getWarnaDiminta(Connection conn, int idChat) throws SQLException {
        List<String> hasil = new ArrayList<>();
        String sql = "SELECT w.nama_warna FROM meminta_warna mw "
                + "JOIN warna_pembungkus w ON w.id_warna = mw.id_warna "
                + "WHERE mw.id_chat = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idChat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(rs.getString("nama_warna"));
                }
            }
        }
        return hasil;
    }

    private List<String> getBungaDiminta(Connection conn, int idChat) throws SQLException {
        List<String> hasil = new ArrayList<>();
        String sql = "SELECT b.tipe_bunga, b.warna_bunga, mb.jumlah_diminta "
                + "FROM meminta_bunga mb "
                + "JOIN bunga b ON b.id_bunga = mb.id_bunga "
                + "WHERE mb.id_chat = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idChat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(rs.getString("tipe_bunga") + " " + rs.getString("warna_bunga")
                            + " (" + rs.getInt("jumlah_diminta") + " tangkai)");
                }
            }
        }
        return hasil;
    }

    private PengajuanChat mapPengajuan(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("tanggal_pengajuan");
        PengajuanChat c = new PengajuanChat(
                rs.getInt("id_chat"),
                rs.getInt("id_user"),
                rs.getString("nama_user"),
                rs.getString("topik_chat"),
                rs.getString("catatan_tambahan"),
                rs.getString("status_chat"),
                ts != null ? ts.toLocalDateTime() : LocalDateTime.now()
        );
        int idAdmin = rs.getInt("id_admin");
        c.setIdAdmin(rs.wasNull() ? null : idAdmin);
        c.setBelumDibaca(rs.getInt("unread"));
        return c;
    }
}

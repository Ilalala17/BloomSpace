package bloomspace.dao;

import bloomspace.model.RiwayatStatusPesanan;
import bloomspace.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel `riwayat_pesanan` pada database/bloomspace.sql.
 * Mencatat setiap perubahan status pesanan dan mengambil timeline untuk Track Order.
 */
public class RiwayatStatusPesananDAO {

    public int insert(RiwayatStatusPesanan riwayat) throws SQLException {
        try (Connection conn = KoneksiDatabase.getConnection()) {
            return insert(conn, riwayat);
        }
    }

    public int insert(Connection conn, RiwayatStatusPesanan riwayat) throws SQLException {
        String sql = "INSERT INTO riwayat_pesanan (id_pesanan, status_sebelumnya, status_terbaru, "
                + "kode_promo_snapshot, potongan_promo, total_akhir, waktu_perubahan, keterangan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, riwayat.getIdPesanan());
            ps.setString(2, riwayat.getStatusSebelumnya());
            ps.setString(3, riwayat.getStatusTerbaru());
            ps.setString(4, riwayat.getKodePromoSnapshot());
            ps.setDouble(5, riwayat.getPotonganPromo());
            ps.setDouble(6, riwayat.getTotalAkhir());
            LocalDateTime waktu = riwayat.getWaktuPerubahan() != null
                    ? riwayat.getWaktuPerubahan()
                    : LocalDateTime.now();
            ps.setTimestamp(7, Timestamp.valueOf(waktu));
            ps.setString(8, riwayat.getKeterangan());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    riwayat.setIdRiwayat(id);
                    return id;
                }
            }
        }
        throw new SQLException("Gagal menyimpan riwayat status pesanan.");
    }

    public List<RiwayatStatusPesanan> getByPesanan(int idPesanan) throws SQLException {
        List<RiwayatStatusPesanan> daftar = new ArrayList<>();
        String sql = "SELECT id_riwayat, id_pesanan, status_sebelumnya, status_terbaru, "
                + "kode_promo_snapshot, potongan_promo, total_akhir, waktu_perubahan, keterangan "
                + "FROM riwayat_pesanan WHERE id_pesanan = ? ORDER BY waktu_perubahan ASC, id_riwayat ASC";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RiwayatStatusPesanan r = new RiwayatStatusPesanan();
                    r.setIdRiwayat(rs.getInt("id_riwayat"));
                    r.setIdPesanan(rs.getInt("id_pesanan"));
                    r.setStatusSebelumnya(rs.getString("status_sebelumnya"));
                    r.setStatusTerbaru(rs.getString("status_terbaru"));
                    r.setKodePromoSnapshot(rs.getString("kode_promo_snapshot"));
                    r.setPotonganPromo(rs.getDouble("potongan_promo"));
                    r.setTotalAkhir(rs.getDouble("total_akhir"));
                    Timestamp ts = rs.getTimestamp("waktu_perubahan");
                    r.setWaktuPerubahan(ts != null ? ts.toLocalDateTime() : null);
                    r.setKeterangan(rs.getString("keterangan"));
                    daftar.add(r);
                }
            }
        }
        return daftar;
    }
}

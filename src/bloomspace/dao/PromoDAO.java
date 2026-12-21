package bloomspace.dao;

import bloomspace.model.Promo;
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

/**
 * DAO untuk tabel `promo`.
 * Menyediakan operasi CRUD lengkap serta pembaruan status otomatis ke "habis"
 * saat countdown promo berakhir.
 */
public class PromoDAO {

    public List<Promo> getAll() throws SQLException {
        List<Promo> daftar = new ArrayList<>();
        String sql = "SELECT id_promo, id_admin, kode_promo, nama_promo, jenis_diskon, "
                + "nilai_diskon, min_pembelian, maks_diskon, kuota, tanggal_mulai, "
                + "tanggal_selesai, status_promo FROM promo ORDER BY id_promo DESC";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }
        return daftar;
    }

    public Promo findAktif() throws SQLException {
        String sql = "SELECT id_promo, id_admin, kode_promo, nama_promo, jenis_diskon, "
                + "nilai_diskon, min_pembelian, maks_diskon, kuota, tanggal_mulai, "
                + "tanggal_selesai, status_promo FROM promo "
                + "WHERE status_promo = 'aktif' AND tanggal_selesai > NOW() "
                + "ORDER BY tanggal_selesai ASC LIMIT 1";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapRow(rs);
            }
        }
        return null;
    }

    public Promo findByKode(String kodePromo) throws SQLException {
        String sql = "SELECT id_promo, id_admin, kode_promo, nama_promo, jenis_diskon, "
                + "nilai_diskon, min_pembelian, maks_diskon, kuota, tanggal_mulai, "
                + "tanggal_selesai, status_promo FROM promo WHERE UPPER(kode_promo) = UPPER(?) LIMIT 1";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodePromo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int insert(Promo promo) throws SQLException {
        String sql = "INSERT INTO promo (id_admin, kode_promo, nama_promo, jenis_diskon, "
                + "nilai_diskon, min_pembelian, maks_diskon, kuota, tanggal_mulai, "
                + "tanggal_selesai, status_promo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiStatement(ps, promo);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    promo.setIdPromo(id);
                    return id;
                }
            }
        }
        throw new SQLException("Gagal menambahkan promo.");
    }

    public boolean update(Promo promo) throws SQLException {
        String sql = "UPDATE promo SET id_admin = ?, kode_promo = ?, nama_promo = ?, "
                + "jenis_diskon = ?, nilai_diskon = ?, min_pembelian = ?, maks_diskon = ?, "
                + "kuota = ?, tanggal_mulai = ?, tanggal_selesai = ?, status_promo = ? "
                + "WHERE id_promo = ?";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiStatement(ps, promo);
            ps.setInt(12, promo.getIdPromo());
            return ps.executeUpdate() > 0;
        }
    }

    /** Dipanggil otomatis ketika countdown promo mencapai 00:00:00. */
    public boolean tandaiHabis(int idPromo) throws SQLException {
        String sql = "UPDATE promo SET status_promo = 'habis' WHERE id_promo = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPromo);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPromo) throws SQLException {
        String sql = "DELETE FROM promo WHERE id_promo = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPromo);
            return ps.executeUpdate() > 0;
        }
    }

    private void isiStatement(PreparedStatement ps, Promo promo) throws SQLException {
        if (promo.getIdAdmin() == null) {
            ps.setNull(1, Types.INTEGER);
        } else {
            ps.setInt(1, promo.getIdAdmin());
        }
        ps.setString(2, promo.getKodePromo());
        ps.setString(3, promo.getNamaPromo());
        ps.setString(4, promo.getJenisDiskon());
        ps.setDouble(5, promo.getNilaiDiskon());
        ps.setDouble(6, promo.getMinPembelian());
        if (promo.getMaksDiskon() == null) {
            ps.setNull(7, Types.DECIMAL);
        } else {
            ps.setDouble(7, promo.getMaksDiskon());
        }
        if (promo.getKuota() == null) {
            ps.setNull(8, Types.INTEGER);
        } else {
            ps.setInt(8, promo.getKuota());
        }
        LocalDateTime mulai = promo.getTanggalMulai() != null ? promo.getTanggalMulai() : LocalDateTime.now();
        LocalDateTime selesai = promo.getTanggalSelesai() != null ? promo.getTanggalSelesai() : mulai.plusHours(1);
        ps.setTimestamp(9, Timestamp.valueOf(mulai));
        ps.setTimestamp(10, Timestamp.valueOf(selesai));
        ps.setString(11, promo.getStatusPromo() != null ? promo.getStatusPromo() : "aktif");
    }

    private Promo mapRow(ResultSet rs) throws SQLException {
        Promo p = new Promo();
        p.setIdPromo(rs.getInt("id_promo"));
        int idAdmin = rs.getInt("id_admin");
        p.setIdAdmin(rs.wasNull() ? null : idAdmin);
        p.setKodePromo(rs.getString("kode_promo"));
        p.setNamaPromo(rs.getString("nama_promo"));
        p.setJenisDiskon(rs.getString("jenis_diskon"));
        p.setNilaiDiskon(rs.getDouble("nilai_diskon"));
        p.setMinPembelian(rs.getDouble("min_pembelian"));
        double maks = rs.getDouble("maks_diskon");
        p.setMaksDiskon(rs.wasNull() ? null : maks);
        int kuota = rs.getInt("kuota");
        p.setKuota(rs.wasNull() ? null : kuota);
        Timestamp tMulai = rs.getTimestamp("tanggal_mulai");
        Timestamp tSelesai = rs.getTimestamp("tanggal_selesai");
        p.setTanggalMulai(tMulai != null ? tMulai.toLocalDateTime() : null);
        p.setTanggalSelesai(tSelesai != null ? tSelesai.toLocalDateTime() : null);
        p.setStatusPromo(rs.getString("status_promo"));
        return p;
    }
}

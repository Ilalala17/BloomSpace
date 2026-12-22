package bloomspace.dao;

import bloomspace.model.Admin;
import bloomspace.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO untuk tabel `admin`.
 * Memvalidasi login admin ke database MySQL menggunakan JDBC.
 */
public class AdminDAO {

    public Admin login(String identifier, String password) throws SQLException {
        if (identifier == null || identifier.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        String sql = "SELECT id_admin, nama_admin, email, password, no_hp FROM admin "
                + "WHERE (LOWER(email) = LOWER(?) OR LOWER(nama_admin) = LOWER(?)) "
                + "AND password = ? LIMIT 1";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identifier.trim());
            ps.setString(2, identifier.trim());
            ps.setString(3, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Admin a = new Admin();
                    a.setIdAdmin(rs.getInt("id_admin"));
                    a.setNamaAdmin(rs.getString("nama_admin"));
                    a.setEmail(rs.getString("email"));
                    a.setPassword(rs.getString("password"));
                    a.setNoHp(rs.getString("no_hp"));
                    return a;
                }
            }
        }
        return null;
    }

    public boolean adaAdminDiDatabase() throws SQLException {
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM admin");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }
}

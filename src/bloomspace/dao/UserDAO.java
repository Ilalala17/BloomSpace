package bloomspace.dao;

import bloomspace.model.User;
import bloomspace.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DAO untuk tabel user.
 * Mencari data pelanggan berdasarkan nomor HP dan membuat data user tamu
 * saat checkout tanpa login, sehingga pesanan tetap dapat disimpan ke database.
 */
public class UserDAO {

    public User findByNoHp(Connection connection, String noHp) throws SQLException {
        if (noHp == null || noHp.isBlank()) {
            return null;
        }
        String sql = "SELECT id_user, nama_user, email, password, no_hp, alamat "
                + "FROM user WHERE no_hp = ? ORDER BY id_user LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noHp);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new User(
                            resultSet.getInt("id_user"),
                            resultSet.getString("nama_user"),
                            resultSet.getString("email"),
                            resultSet.getString("password"),
                            resultSet.getString("no_hp"),
                            resultSet.getString("alamat")
                    );
                }
            }
        }
        return null;
    }

    public User findOrCreate(Connection connection, User user) throws SQLException {
        User tersimpan = findByNoHp(connection, user.getNoHp());
        if (tersimpan == null && user.getEmail() != null && !user.getEmail().isBlank()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT id_user, nama_user, email, password, no_hp, alamat "
                            + "FROM user WHERE LOWER(email) = LOWER(?) ORDER BY id_user LIMIT 1")) {
                ps.setString(1, user.getEmail().trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new User(
                                rs.getInt("id_user"),
                                rs.getString("nama_user"),
                                rs.getString("email"),
                                rs.getString("password"),
                                rs.getString("no_hp"),
                                rs.getString("alamat")
                        );
                    }
                }
            }
        }
        if (tersimpan != null) {
            if (user.getAlamat() != null && !user.getAlamat().isBlank()) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE user SET alamat = ? WHERE id_user = ?")) {
                    statement.setString(1, user.getAlamat());
                    statement.setInt(2, tersimpan.getIdUser());
                    statement.executeUpdate();
                }
                tersimpan.setAlamat(user.getAlamat());
            }
            return tersimpan;
        }

        String email = user.getEmail();
        if (email == null || email.isBlank()) {
            String nomorBersih = user.getNoHp() == null ? "guest" : user.getNoHp().replaceAll("[^0-9]", "");
            email = "guest_" + (nomorBersih.isBlank() ? "bloomspace" : nomorBersih) + "@bloomspace.local";
        }
        String password = user.getPassword() == null || user.getPassword().isBlank()
                ? "-" : user.getPassword();

        String sql = "INSERT INTO user (nama_user, email, password, no_hp, alamat) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getNamaUser());
            statement.setString(2, email);
            statement.setString(3, password);
            statement.setString(4, user.getNoHp());
            statement.setString(5, user.getAlamat());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    int idUser = keys.getInt(1);
                    user.setIdUser(idUser);
                    user.setEmail(email);
                    user.setPassword(password);
                }
            }
        }
        return user;
    }

    public User login(String identifier, String password) throws SQLException {
        if (identifier == null || identifier.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        String sql = "SELECT id_user, nama_user, email, password, no_hp, alamat FROM user "
                + "WHERE (LOWER(email) = LOWER(?) OR LOWER(nama_user) = LOWER(?)) "
                + "AND password = ? LIMIT 1";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, identifier.trim());
            statement.setString(2, identifier.trim());
            statement.setString(3, password);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id_user"),
                            rs.getString("nama_user"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getString("no_hp"),
                            rs.getString("alamat")
                    );
                }
            }
        }
        return null;
    }

    public User register(String nama, String email, String password) throws SQLException {
        String cekSql = "SELECT id_user FROM user WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection connection = KoneksiDatabase.getConnection()) {
            try (PreparedStatement cek = connection.prepareStatement(cekSql)) {
                cek.setString(1, email.trim());
                try (ResultSet rs = cek.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException("Email sudah terdaftar.");
                    }
                }
            }
            String sql = "INSERT INTO user (nama_user, email, password) VALUES (?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nama.trim());
                ps.setString(2, email.trim());
                ps.setString(3, password);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return new User(keys.getInt(1), nama.trim(), email.trim(), password, null, null);
                    }
                }
            }
        }
        throw new SQLException("Gagal mendaftarkan user.");
    }
}

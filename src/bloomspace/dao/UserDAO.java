package bloomspace.dao;

import bloomspace.model.User;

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
}

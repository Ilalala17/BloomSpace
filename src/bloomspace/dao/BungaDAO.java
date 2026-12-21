package bloomspace.dao;

import bloomspace.model.Bunga;
import bloomspace.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel bunga.
 * Mengambil data jenis bunga, warna, harga per tangkai, dan stok
 * yang dipakai pada fitur Custom Bouquet.
 */
public class BungaDAO {

    public List<Bunga> findAll() throws SQLException {
        List<Bunga> daftar = new ArrayList<>();
        String sql = "SELECT id_bunga, tipe_bunga, warna_bunga, harga_tangkai, stok "
                + "FROM bunga ORDER BY id_bunga";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                daftar.add(map(resultSet));
            }
        }
        return daftar;
    }

    public Bunga findById(int idBunga) throws SQLException {
        String sql = "SELECT id_bunga, tipe_bunga, warna_bunga, harga_tangkai, stok "
                + "FROM bunga WHERE id_bunga = ?";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idBunga);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    private Bunga map(ResultSet resultSet) throws SQLException {
        return new Bunga(
                resultSet.getInt("id_bunga"),
                resultSet.getString("tipe_bunga"),
                resultSet.getString("warna_bunga"),
                resultSet.getDouble("harga_tangkai"),
                resultSet.getInt("stok")
        );
    }
}

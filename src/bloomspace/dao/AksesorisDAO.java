package bloomspace.dao;

import bloomspace.model.Aksesoris;
import bloomspace.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel aksesoris.
 * Mengambil data aksesoris tambahan seperti kartu ucapan
 * yang dapat dipilih customer pada fitur Custom Bouquet.
 */
public class AksesorisDAO {

    public List<Aksesoris> findAll() throws SQLException {
        List<Aksesoris> daftar = new ArrayList<>();
        String sql = "SELECT id_aksesoris, nama_aksesoris, kategori, harga, stok "
                + "FROM aksesoris ORDER BY id_aksesoris";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                daftar.add(map(resultSet));
            }
        }
        return daftar;
    }

    public List<Aksesoris> findByKategori(String kategori) throws SQLException {
        List<Aksesoris> daftar = new ArrayList<>();
        String sql = "SELECT id_aksesoris, nama_aksesoris, kategori, harga, stok "
                + "FROM aksesoris WHERE kategori = ? ORDER BY id_aksesoris";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, kategori);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    daftar.add(map(resultSet));
                }
            }
        }
        return daftar;
    }

    private Aksesoris map(ResultSet resultSet) throws SQLException {
        return new Aksesoris(
                resultSet.getInt("id_aksesoris"),
                resultSet.getString("nama_aksesoris"),
                resultSet.getString("kategori"),
                resultSet.getDouble("harga"),
                resultSet.getInt("stok")
        );
    }
}

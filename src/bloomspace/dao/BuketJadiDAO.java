package bloomspace.dao;

import bloomspace.model.BuketJadi;
import bloomspace.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel buket_jadi.
 * Mengambil data katalog buket siap pilih dari database MySQL
 * untuk ditampilkan pada halaman katalog dan detail buket.
 */
public class BuketJadiDAO {

    public List<BuketJadi> findAll() throws SQLException {
        List<BuketJadi> daftar = new ArrayList<>();
        String sql = "SELECT id_buket, nama_buket, deskripsi, harga, stok "
                + "FROM buket_jadi ORDER BY id_buket";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                daftar.add(map(resultSet));
            }
        }
        return daftar;
    }

    public BuketJadi findById(int idBuket) throws SQLException {
        String sql = "SELECT id_buket, nama_buket, deskripsi, harga, stok "
                + "FROM buket_jadi WHERE id_buket = ?";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idBuket);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    public BuketJadi findByNama(String namaBuket) throws SQLException {
        String sql = "SELECT id_buket, nama_buket, deskripsi, harga, stok "
                + "FROM buket_jadi WHERE nama_buket = ?";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, namaBuket);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }
        return null;
    }

    public int insert(BuketJadi buket) throws SQLException {
        String sql = "INSERT INTO buket_jadi (nama_buket, deskripsi, harga, stok) VALUES (?, ?, ?, ?)";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, buket.getNamaBuket());
            statement.setString(2, buket.getDeskripsi());
            statement.setDouble(3, buket.getHarga());
            statement.setInt(4, buket.cekStok());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    buket.setIdBuket(id);
                    return id;
                }
            }
        }
        throw new SQLException("Gagal menambahkan buket.");
    }

    public boolean update(BuketJadi buket) throws SQLException {
        String sql = "UPDATE buket_jadi SET nama_buket = ?, deskripsi = ?, harga = ?, stok = ? "
                + "WHERE id_buket = ?";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, buket.getNamaBuket());
            statement.setString(2, buket.getDeskripsi());
            statement.setDouble(3, buket.getHarga());
            statement.setInt(4, buket.cekStok());
            statement.setInt(5, buket.getIdBuket());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int idBuket) throws SQLException {
        String sql = "DELETE FROM buket_jadi WHERE id_buket = ?";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idBuket);
            return statement.executeUpdate() > 0;
        }
    }

    private BuketJadi map(ResultSet resultSet) throws SQLException {
        return new BuketJadi(
                resultSet.getInt("id_buket"),
                resultSet.getString("nama_buket"),
                resultSet.getString("deskripsi"),
                resultSet.getDouble("harga"),
                resultSet.getInt("stok")
        );
    }
}

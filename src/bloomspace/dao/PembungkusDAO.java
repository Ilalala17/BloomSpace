package bloomspace.dao;

import bloomspace.model.Pembungkus;
import bloomspace.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel pembungkus.
 * Mengambil data jenis wrapping beserta harga dan stoknya
 * untuk pilihan pembungkus pada fitur Custom Bouquet.
 */
public class PembungkusDAO {

    public List<Pembungkus> findAll() throws SQLException {
        List<Pembungkus> daftar = new ArrayList<>();
        String sql = "SELECT id_pembungkus, jenis_pembungkus, harga, stok "
                + "FROM pembungkus ORDER BY id_pembungkus";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                daftar.add(map(resultSet));
            }
        }
        return daftar;
    }

    private Pembungkus map(ResultSet resultSet) throws SQLException {
        return new Pembungkus(
                resultSet.getInt("id_pembungkus"),
                resultSet.getString("jenis_pembungkus"),
                resultSet.getDouble("harga"),
                resultSet.getInt("stok")
        );
    }
}

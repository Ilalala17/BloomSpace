package bloomspace.dao;

import bloomspace.model.WarnaPembungkus;
import bloomspace.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk tabel warna_pembungkus.
 * Mengambil data pilihan warna pembungkus beserta kode warnanya
 * yang ditampilkan pada fitur Custom Bouquet.
 */
public class WarnaPembungkusDAO {

    public List<WarnaPembungkus> findAll() throws SQLException {
        List<WarnaPembungkus> daftar = new ArrayList<>();
        String sql = "SELECT id_warna, nama_warna, kode_warna "
                + "FROM warna_pembungkus ORDER BY id_warna";
        try (Connection connection = KoneksiDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                daftar.add(map(resultSet));
            }
        }
        return daftar;
    }

    private WarnaPembungkus map(ResultSet resultSet) throws SQLException {
        return new WarnaPembungkus(
                resultSet.getInt("id_warna"),
                resultSet.getString("nama_warna"),
                resultSet.getString("kode_warna")
        );
    }
}

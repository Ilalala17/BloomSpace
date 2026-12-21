package bloomspace.dao;

import bloomspace.model.DetailPemilihanBunga;
import bloomspace.model.ItemKeranjang;
import bloomspace.model.Pembayaran;
import bloomspace.model.Pesanan;
import bloomspace.model.StatusPesanan;
import bloomspace.model.User;
import bloomspace.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO untuk tabel pesanan.
 * Menyimpan checkout dalam satu transaksi JDBC: data user tamu, pesanan,
 * detail pesanan, pembayaran, dan komposisi bunga buket custom.
 */
public class PesananDAO {

    public int simpanCheckout(User user, Pesanan pesanan, Pembayaran pembayaran,
                              List<ItemKeranjang> daftarItem) throws SQLException {
        if (pesanan.getDaftarDetail().isEmpty()) {
            throw new SQLException("Pesanan tidak memiliki detail item.");
        }

        try (Connection connection = KoneksiDatabase.getConnection()) {
            boolean autoCommitAwal = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                User userTersimpan = new UserDAO().findOrCreate(connection, user);
                user.setIdUser(userTersimpan.getIdUser());
                pesanan.setIdUser(userTersimpan.getIdUser());

                if (pesanan.getTanggalPesanan() == null) {
                    pesanan.setTanggalPesanan(new Date());
                }
                if (pesanan.getStatusPesanan() == null || pesanan.getStatusPesanan().isBlank()) {
                    pesanan.setStatusPesanan(StatusPesanan.MENUNGGU.keDatabase());
                }
                pesanan.hitungTotalHarga();

                int idPesanan = insertPesanan(connection, pesanan);
                pesanan.setIdPesanan(idPesanan);

                new DetailPesananDAO().insertAll(connection, idPesanan, pesanan.getDaftarDetail());
                new PembayaranDAO().insert(connection, idPesanan, pembayaran);
                insertMemilihBunga(connection, idPesanan, daftarItem);

                connection.commit();
                return idPesanan;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(autoCommitAwal);
            }
        }
    }

    private int insertPesanan(Connection connection, Pesanan pesanan) throws SQLException {
        String sql = "INSERT INTO pesanan (id_user, tanggal_pesan, kategori_pesanan, total_harga, "
                + "status_pesanan, catatan, potongan_nominal) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, pesanan.getIdUser());
            statement.setTimestamp(2, new Timestamp(pesanan.getTanggalPesanan().getTime()));
            statement.setString(3, pesanan.getKategoriPesanan());
            statement.setDouble(4, pesanan.getTotalHarga());
            statement.setString(5, pesanan.getStatusPesanan());
            statement.setString(6, pesanan.getCatatan());
            statement.setDouble(7, 0);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Gagal mendapatkan id_pesanan.");
    }

    private void insertMemilihBunga(Connection connection, int idPesanan,
                                    List<ItemKeranjang> daftarItem) throws SQLException {
        if (daftarItem == null || daftarItem.isEmpty()) {
            return;
        }
        Map<Integer, Integer> kebutuhanBunga = new LinkedHashMap<>();
        for (ItemKeranjang item : daftarItem) {
            if (!item.isCustom()) {
                continue;
            }
            for (DetailPemilihanBunga detail : item.getDetailBunga()) {
                if (detail.getBunga() == null || detail.getJumlahTangkai() <= 0) {
                    continue;
                }
                int idBunga = detail.getBunga().getIdBunga();
                int jumlah = detail.getJumlahTangkai() * item.getJumlah();
                kebutuhanBunga.merge(idBunga, jumlah, Integer::sum);
            }
        }
        if (kebutuhanBunga.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO memilih_bunga (id_pesanan, id_bunga, jumlah_tangkai) "
                + "VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Map.Entry<Integer, Integer> entry : kebutuhanBunga.entrySet()) {
                statement.setInt(1, idPesanan);
                statement.setInt(2, entry.getKey());
                statement.setInt(3, entry.getValue());
                statement.executeUpdate();
            }
        }
    }
}

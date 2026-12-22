package bloomspace.dao;

import bloomspace.model.Pembayaran;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DAO untuk tabel pembayaran.
 * Mencatat metode pembayaran yang dipilih customer dan status awal pembayaran
 * pada saat checkout; konfirmasi pembayaran tetap dilakukan oleh admin.
 */
public class PembayaranDAO {

    public void insert(Connection connection, int idPesanan, Pembayaran pembayaran)
            throws SQLException {
        String sql = "INSERT INTO pembayaran (id_pesanan, metode_pembayaran, status_pembayaran, "
                + "total_bayar, ongkir, potongan_promo, biaya_aksesoris, biaya_pembungkus, subtotal_produk) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String metode = pembayaran.getMetodePembayaran() == null
                ? "TRANSFER" : pembayaran.getMetodePembayaran();
        String status = pembayaran.getStatusPembayaran() == null
                ? "menunggu" : pembayaran.getStatusPembayaran();

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, idPesanan);
            statement.setString(2, metode);
            statement.setString(3, status);
            statement.setDouble(4, pembayaran.getJumlahBayar());
            statement.setDouble(5, pembayaran.getOngkir());
            statement.setDouble(6, pembayaran.getPotonganPromo());
            statement.setDouble(7, pembayaran.getBiayaAksesoris());
            statement.setDouble(8, pembayaran.getBiayaPembungkus());
            statement.setDouble(9, pembayaran.getSubtotalProduk());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    pembayaran.setIdPembayaran(keys.getInt(1));
                }
            }
        }
    }

    /** Menandai pembayaran pesanan sudah diverifikasi oleh admin. */
    public boolean verifikasiPembayaran(int idPesanan) throws SQLException {
        String sql = "UPDATE pembayaran SET status_pembayaran = 'lunas', tanggal_bayar = NOW() "
                + "WHERE id_pesanan = ?";
        try (Connection conn = bloomspace.util.KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            return ps.executeUpdate() > 0;
        }
    }
}

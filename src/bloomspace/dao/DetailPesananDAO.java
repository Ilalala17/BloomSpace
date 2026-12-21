package bloomspace.dao;

import bloomspace.model.DetailPesanan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * DAO untuk tabel detail_pesanan.
 * Menyimpan rincian item pesanan (buket siap pilih maupun custom)
 * dalam transaksi checkout yang sama dengan tabel pesanan.
 */
public class DetailPesananDAO {

    public void insertAll(Connection connection, int idPesanan, List<DetailPesanan> daftarDetail)
            throws SQLException {
        if (daftarDetail == null || daftarDetail.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO detail_pesanan (id_pesanan, jenis_item, nama_item, jumlah, "
                + "harga_satuan, biaya_pembungkus, biaya_aksesoris, potongan_promo, subtotal) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            for (DetailPesanan detail : daftarDetail) {
                detail.hitungSubtotal();
                String nama = detail.getNamaItem() == null ? "Item" : detail.getNamaItem();
                if (nama.length() > 100) {
                    nama = nama.substring(0, 100);
                }
                String jenis = detail.getJenisItem() == null ? "Buket" : detail.getJenisItem();
                if (jenis.length() > 30) {
                    jenis = jenis.substring(0, 30);
                }

                statement.setInt(1, idPesanan);
                statement.setString(2, jenis);
                statement.setString(3, nama);
                statement.setInt(4, detail.getJumlah());
                statement.setDouble(5, detail.getHargaSatuan());
                statement.setDouble(6, detail.getBiayaPembungkus());
                statement.setDouble(7, detail.getBiayaAksesoris());
                statement.setDouble(8, detail.getPotonganPromo());
                statement.setDouble(9, detail.getSubtotal());
                statement.executeUpdate();
            }
        }
    }
}

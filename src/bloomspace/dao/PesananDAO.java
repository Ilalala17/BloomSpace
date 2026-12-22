package bloomspace.dao;

import bloomspace.model.DetailPemilihanBunga;
import bloomspace.model.ItemKeranjang;
import bloomspace.model.Pembayaran;
import bloomspace.model.Pesanan;
import bloomspace.model.RiwayatStatusPesanan;
import bloomspace.model.StatusPesanan;
import bloomspace.model.User;
import bloomspace.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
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

                int idPesanan = insertPesanan(connection, pesanan, pembayaran.getPotonganPromo());
                pesanan.setIdPesanan(idPesanan);

                new DetailPesananDAO().insertAll(connection, idPesanan, pesanan.getDaftarDetail());
                new PembayaranDAO().insert(connection, idPesanan, pembayaran);
                insertMemilihBunga(connection, idPesanan, daftarItem);
                kurangiStokDanSimpanMemesan(connection, idPesanan, daftarItem);

                double totalAkhir = Math.max(0, pesanan.getTotalHarga() - pembayaran.getPotonganPromo());
                RiwayatStatusPesanan awal = new RiwayatStatusPesanan(
                        idPesanan,
                        null,
                        pesanan.getStatusPesanan(),
                        totalAkhir,
                        pembayaran.getPotonganPromo() > 0
                                ? "Pesanan berhasil dibuat dengan potongan promo."
                                : "Pesanan berhasil dibuat oleh pelanggan."
                );
                awal.setPotonganPromo(pembayaran.getPotonganPromo());
                new RiwayatStatusPesananDAO().insert(connection, awal);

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

    private int insertPesanan(Connection connection, Pesanan pesanan, double potonganPromo) throws SQLException {
        String sql = "INSERT INTO pesanan (id_user, tanggal_pesan, kategori_pesanan, total_harga, "
                + "status_pesanan, catatan, potongan_nominal) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, pesanan.getIdUser());
            statement.setTimestamp(2, new Timestamp(pesanan.getTanggalPesanan().getTime()));
            statement.setString(3, pesanan.getKategoriPesanan());
            statement.setDouble(4, Math.max(0, pesanan.getTotalHarga() - potonganPromo));
            statement.setString(5, pesanan.getStatusPesanan());
            statement.setString(6, pesanan.getCatatan());
            statement.setDouble(7, Math.max(0, potonganPromo));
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

    /**
     * Mengurangi stok `buket_jadi` (dan mencatat relasi `memesan`) serta
     * mengurangi stok `bunga` setelah checkout berhasil dalam transaksi JDBC.
     */
    private void kurangiStokDanSimpanMemesan(Connection connection, int idPesanan,
                                             List<ItemKeranjang> daftarItem) throws SQLException {
        if (daftarItem == null || daftarItem.isEmpty()) {
            return;
        }
        String sqlMemesan = "INSERT INTO memesan (id_pesanan, id_buket, jumlah_buket) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE jumlah_buket = jumlah_buket + VALUES(jumlah_buket)";
        String sqlKurangiBuket = "UPDATE buket_jadi SET stok = stok - ? WHERE id_buket = ? AND stok >= ?";
        String sqlKurangiBunga = "UPDATE bunga SET stok = stok - ? WHERE id_bunga = ? AND stok >= ?";

        for (ItemKeranjang item : daftarItem) {
            if (!item.isCustom()) {
                int idBuket = item.getIdReferensi();
                int qty = Math.max(1, item.getJumlah());
                if (idBuket > 0) {
                    try (PreparedStatement ps = connection.prepareStatement(sqlKurangiBuket)) {
                        ps.setInt(1, qty);
                        ps.setInt(2, idBuket);
                        ps.setInt(3, qty);
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Stok buket \"" + item.getNamaItem() + "\" tidak mencukupi.");
                        }
                    }
                    try (PreparedStatement ps = connection.prepareStatement(sqlMemesan)) {
                        ps.setInt(1, idPesanan);
                        ps.setInt(2, idBuket);
                        ps.setInt(3, qty);
                        ps.executeUpdate();
                    }
                }
            } else {
                for (DetailPemilihanBunga detail : item.getDetailBunga()) {
                    if (detail.getBunga() == null || detail.getJumlahTangkai() <= 0) {
                        continue;
                    }
                    int totalTangkai = detail.getJumlahTangkai() * Math.max(1, item.getJumlah());
                    try (PreparedStatement ps = connection.prepareStatement(sqlKurangiBunga)) {
                        ps.setInt(1, totalTangkai);
                        ps.setInt(2, detail.getBunga().getIdBunga());
                        ps.setInt(3, totalTangkai);
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Stok bunga \"" + detail.getBunga().getTipeBunga()
                                    + " " + detail.getBunga().getWarnaBunga() + "\" tidak mencukupi.");
                        }
                    }
                }
            }
        }
    }

    // ================= FITUR ADMIN & TRACK ORDER (ORANG 4) =================

    /** Ringkasan pesanan beserta info pelanggan untuk halaman Admin dan Track Order. */
    public static class RingkasanPesanan {
        private final Pesanan pesanan;
        private final String namaUser;
        private final String noHp;
        private final String email;

        public RingkasanPesanan(Pesanan pesanan, String namaUser, String noHp, String email) {
            this.pesanan = pesanan;
            this.namaUser = namaUser;
            this.noHp = noHp;
            this.email = email;
        }

        public Pesanan getPesanan() {
            return pesanan;
        }

        public String getNamaUser() {
            return namaUser != null ? namaUser : "-";
        }

        public String getNoHp() {
            return noHp != null ? noHp : "-";
        }

        public String getEmail() {
            return email != null ? email : "-";
        }
    }

    public List<RingkasanPesanan> getAll(String filterStatus) throws SQLException {
        List<RingkasanPesanan> hasil = new ArrayList<>();
        boolean pakaiFilter = filterStatus != null && !filterStatus.isBlank()
                && !"semua".equalsIgnoreCase(filterStatus);

        String sql = "SELECT p.id_pesanan, p.id_user, p.tanggal_pesan, p.kategori_pesanan, "
                + "p.total_harga, p.status_pesanan, p.catatan, "
                + "u.nama_user, u.no_hp, u.email, "
                + "pb.metode_pembayaran "
                + "FROM pesanan p "
                + "JOIN user u ON u.id_user = p.id_user "
                + "LEFT JOIN pembayaran pb ON pb.id_pesanan = p.id_pesanan "
                + (pakaiFilter ? "WHERE LOWER(p.status_pesanan) = LOWER(?) " : "")
                + "ORDER BY p.tanggal_pesan DESC, p.id_pesanan DESC";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (pakaiFilter) {
                ps.setString(1, filterStatus);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRingkasan(rs));
                }
            }
        }
        return hasil;
    }

    public RingkasanPesanan findById(int idPesanan) throws SQLException {
        String sql = "SELECT p.id_pesanan, p.id_user, p.tanggal_pesan, p.kategori_pesanan, "
                + "p.total_harga, p.status_pesanan, p.catatan, "
                + "u.nama_user, u.no_hp, u.email, "
                + "pb.metode_pembayaran "
                + "FROM pesanan p "
                + "JOIN user u ON u.id_user = p.id_user "
                + "LEFT JOIN pembayaran pb ON pb.id_pesanan = p.id_pesanan "
                + "WHERE p.id_pesanan = ? LIMIT 1";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRingkasan(rs);
                }
            }
        }
        return null;
    }

    public RingkasanPesanan findForTrack(int idPesanan, String noHp) throws SQLException {
        String sql = "SELECT p.id_pesanan, p.id_user, p.tanggal_pesan, p.kategori_pesanan, "
                + "p.total_harga, p.status_pesanan, p.catatan, "
                + "u.nama_user, u.no_hp, u.email, "
                + "pb.metode_pembayaran "
                + "FROM pesanan p "
                + "JOIN user u ON u.id_user = p.id_user "
                + "LEFT JOIN pembayaran pb ON pb.id_pesanan = p.id_pesanan "
                + "WHERE p.id_pesanan = ? AND TRIM(COALESCE(u.no_hp, '')) = TRIM(?) LIMIT 1";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            ps.setString(2, noHp != null ? noHp : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRingkasan(rs);
                }
            }
        }
        return null;
    }

    /**
     * Memperbarui status pesanan sekaligus mencatat riwayat perubahan status
     * ke tabel `riwayat_pesanan` dalam satu transaksi JDBC.
     */
    public boolean updateStatus(int idPesanan, StatusPesanan statusBaru, String keterangan) throws SQLException {
        if (statusBaru == null) {
            throw new SQLException("Status baru tidak boleh kosong.");
        }
        try (Connection conn = KoneksiDatabase.getConnection()) {
            boolean autoCommitAwal = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String statusLama = null;
                double totalHarga = 0;

                String sqlCek = "SELECT status_pesanan, total_harga FROM pesanan WHERE id_pesanan = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlCek)) {
                    ps.setInt(1, idPesanan);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        statusLama = rs.getString("status_pesanan");
                        totalHarga = rs.getDouble("total_harga");
                    }
                }

                String statusDb = statusBaru.keDatabase();
                String sqlUpdate = "UPDATE pesanan SET status_pesanan = ? WHERE id_pesanan = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                    ps.setString(1, statusDb);
                    ps.setInt(2, idPesanan);
                    ps.executeUpdate();
                }

                String ketFinal = (keterangan == null || keterangan.isBlank())
                        ? "Status diperbarui oleh admin menjadi " + statusDb + "."
                        : keterangan.trim();

                RiwayatStatusPesanan riwayat = new RiwayatStatusPesanan(
                        idPesanan, statusLama, statusDb, totalHarga, ketFinal
                );
                new RiwayatStatusPesananDAO().insert(conn, riwayat);

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitAwal);
            }
        }
    }

    private RingkasanPesanan mapRingkasan(ResultSet rs) throws SQLException {
        Pesanan p = new Pesanan();
        p.setIdPesanan(rs.getInt("id_pesanan"));
        p.setIdUser(rs.getInt("id_user"));
        Timestamp ts = rs.getTimestamp("tanggal_pesan");
        p.setTanggalPesanan(ts != null ? new Date(ts.getTime()) : null);
        p.setKategoriPesanan(rs.getString("kategori_pesanan"));
        p.setTotalHarga(rs.getDouble("total_harga"));
        p.setStatusPesanan(rs.getString("status_pesanan"));
        p.setCatatan(rs.getString("catatan"));
        p.setMetodePembayaran(rs.getString("metode_pembayaran"));

        return new RingkasanPesanan(
                p,
                rs.getString("nama_user"),
                rs.getString("no_hp"),
                rs.getString("email")
        );
    }
}

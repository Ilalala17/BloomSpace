package bloomspace.model;

/**
 * Pilihan metode pembayaran yang dicatat saat checkout.
 * Nilai enum disimpan ke kolom metode_pembayaran pada tabel pembayaran
 * dan ditampilkan dengan label yang ramah pengguna di halaman checkout.
 */
public enum MetodePembayaran {

    TRANSFER("Transfer Bank"),
    E_WALLET("E-Wallet"),
    COD("COD (Bayar di Tempat)");

    private final String label;

    MetodePembayaran(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}

package bloomspace.model;

/**
 * Status siklus hidup sebuah pesanan pelanggan.
 * Nilai enum disimpan dalam huruf kecil pada kolom status_pesanan
 * dan dipakai pada proses checkout serta pelacakan pesanan.
 */
public enum StatusPesanan {

    MENUNGGU,
    DIVERIFIKASI,
    DIPROSES,
    SELESAI,
    DITOLAK;

    public String keDatabase() {
        return name().toLowerCase();
    }

    public static StatusPesanan dariDatabase(String nilai) {
        if (nilai == null) {
            return MENUNGGU;
        }
        try {
            return StatusPesanan.valueOf(nilai.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return MENUNGGU;
        }
    }
}

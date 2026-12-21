package bloomspace.model;

/**
 * Rincian pemilihan satu jenis bunga beserta jumlah tangkainya
 * dalam sebuah rangkaian buket custom.
 * Menghubungkan BuketCustom dengan data Bunga yang dipilih customer.
 */
public class DetailPemilihanBunga {

    private Bunga bunga;
    private int jumlahTangkai;

    public DetailPemilihanBunga() {
    }

    public DetailPemilihanBunga(Bunga bunga, int jumlahTangkai) {
        this.bunga = bunga;
        this.jumlahTangkai = jumlahTangkai;
    }

    public Bunga getBunga() {
        return bunga;
    }

    public void setBunga(Bunga bunga) {
        this.bunga = bunga;
    }

    public int getJumlahTangkai() {
        return jumlahTangkai;
    }

    public void setJumlahTangkai(int jumlahTangkai) {
        this.jumlahTangkai = jumlahTangkai;
    }
}

package bloomspace.model;

/**
 * Data warna pembungkus yang dapat dipilih customer untuk buket custom.
 * Menyimpan id, nama warna, dan kode warna;
 * tampilkanWarna() menampilkan informasi warna pembungkus.
 */
public class WarnaPembungkus {

    private int idWarna;
    private String namaWarna;
    private String kodeWarna;

    public WarnaPembungkus() {
    }

    public WarnaPembungkus(int idWarna, String namaWarna, String kodeWarna) {
        this.idWarna = idWarna;
        this.namaWarna = namaWarna;
        this.kodeWarna = kodeWarna;
    }

    public int getIdWarna() {
        return idWarna;
    }

    public void setIdWarna(int idWarna) {
        this.idWarna = idWarna;
    }

    public String getNamaWarna() {
        return namaWarna;
    }

    public void setNamaWarna(String namaWarna) {
        this.namaWarna = namaWarna;
    }

    public String getKodeWarna() {
        return kodeWarna;
    }

    public void setKodeWarna(String kodeWarna) {
        this.kodeWarna = kodeWarna;
    }

    public void tampilkanWarna() {
        System.out.println("Warna Pembungkus: " + namaWarna + " (" + kodeWarna + ")");
    }
}

package bloomspace.model;

/**
 * Data akun Admin (Florist) yang mengelola toko BloomSpace.
 * Mewarisi class abstrak Pengguna (Modul 1: Inheritance & Encapsulation).
 */
public class Admin extends Pengguna {

    private int idAdmin;
    private String noHp;

    public Admin() {
    }

    public Admin(int idAdmin, String namaAdmin, String email, String password, String noHp) {
        super(namaAdmin, email, password);
        this.idAdmin = idAdmin;
        this.noHp = noHp;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public void setIdAdmin(int idAdmin) {
        this.idAdmin = idAdmin;
    }

    public String getNamaAdmin() {
        return getNama();
    }

    public void setNamaAdmin(String namaAdmin) {
        setNama(namaAdmin);
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }
}

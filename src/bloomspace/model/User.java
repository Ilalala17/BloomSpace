package bloomspace.model;

/**
 * Data pelanggan (customer) BloomSpace.
 * Mewarisi Pengguna dan menyimpan nomor HP serta alamat yang dipakai
 * saat checkout, pencarian pesanan, dan pemetaan ke tabel user.
 */
public class User extends Pengguna {

    private int idUser;
    private String noHp;
    private String alamat;

    public User() {
    }

    public User(int idUser, String namaUser, String email, String password, String noHp, String alamat) {
        super(namaUser, email, password);
        this.idUser = idUser;
        this.noHp = noHp;
        this.alamat = alamat;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getNamaUser() {
        return getNama();
    }

    public void setNamaUser(String namaUser) {
        setNama(namaUser);
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void registrasi() {
        if (nama == null || nama.isBlank() || noHp == null || noHp.isBlank()) {
            throw new IllegalArgumentException("Nama dan nomor HP wajib diisi untuk registrasi.");
        }
    }

    @Override
    public boolean login() {
        return super.login() && noHp != null && !noHp.isBlank();
    }

    public void membuatPesanan() {
        if (idUser <= 0) {
            throw new IllegalStateException("Data user belum tersimpan di database.");
        }
    }

    public void mengajukanChat() {
    }
}

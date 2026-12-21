package bloomspace.model;

/**
 * Kelas abstrak induk untuk seluruh pengguna aplikasi (customer dan admin).
 * Menyimpan nama, email, dan password serta mendefinisikan perilaku login/logout
 * yang diwarisi oleh User dan Admin.
 */
public abstract class Pengguna {

    protected String nama;
    protected String email;
    protected String password;

    public Pengguna() {
    }

    public Pengguna(String nama, String email, String password) {
        this.nama = nama;
        this.email = email;
        this.password = password;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean login() {
        return email != null && !email.isBlank() && password != null && !password.isBlank();
    }

    public void logout() {
    }
}

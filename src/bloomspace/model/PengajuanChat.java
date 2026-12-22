package bloomspace.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model untuk tabel `pengajuan_chat` pada database/bloomspace.sql.
 * Merepresentasikan satu sesi konsultasi antara user dan admin,
 * termasuk daftar pesan (entitas lemah `pesan_chat`) serta request
 * warna pembungkus (`meminta_warna`) dan bunga (`meminta_bunga`).
 */
public class PengajuanChat {

    private int idChat;
    private int idUser;
    private Integer idAdmin;
    private String namaUser;
    private String topikChat;
    private LocalDateTime tanggalPengajuan;
    private String catatanTambahan;
    private String statusChat; // "baru", "dibalas", "selesai"
    private int belumDibaca;

    private final List<String> warnaDiminta = new ArrayList<>();
    private final List<String> bungaDiminta = new ArrayList<>();
    private final List<PesanChat> daftarPesan = new ArrayList<>();

    public PengajuanChat() {
        this.statusChat = "baru";
        this.tanggalPengajuan = LocalDateTime.now();
    }

    public PengajuanChat(int idChat, int idUser, String namaUser, String topikChat,
                         String catatanTambahan, String statusChat, LocalDateTime tanggalPengajuan) {
        this.idChat = idChat;
        this.idUser = idUser;
        this.namaUser = namaUser;
        this.topikChat = topikChat;
        this.catatanTambahan = catatanTambahan;
        this.statusChat = statusChat;
        this.tanggalPengajuan = tanggalPengajuan;
    }

    public int getIdChat() {
        return idChat;
    }

    public void setIdChat(int idChat) {
        this.idChat = idChat;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public Integer getIdAdmin() {
        return idAdmin;
    }

    public void setIdAdmin(Integer idAdmin) {
        this.idAdmin = idAdmin;
    }

    public String getNamaUser() {
        return namaUser != null ? namaUser : "Customer";
    }

    public void setNamaUser(String namaUser) {
        this.namaUser = namaUser;
    }

    public String getTopikChat() {
        return topikChat;
    }

    public void setTopikChat(String topikChat) {
        this.topikChat = topikChat;
    }

    public LocalDateTime getTanggalPengajuan() {
        return tanggalPengajuan;
    }

    public void setTanggalPengajuan(LocalDateTime tanggalPengajuan) {
        this.tanggalPengajuan = tanggalPengajuan;
    }

    public String getCatatanTambahan() {
        return catatanTambahan;
    }

    public void setCatatanTambahan(String catatanTambahan) {
        this.catatanTambahan = catatanTambahan;
    }

    public String getStatusChat() {
        return statusChat;
    }

    public void setStatusChat(String statusChat) {
        this.statusChat = statusChat;
    }

    public int getBelumDibaca() {
        return belumDibaca;
    }

    public void setBelumDibaca(int belumDibaca) {
        this.belumDibaca = belumDibaca;
    }

    public List<String> getWarnaDiminta() {
        return warnaDiminta;
    }

    public List<String> getBungaDiminta() {
        return bungaDiminta;
    }

    public List<PesanChat> getDaftarPesan() {
        return daftarPesan;
    }
}

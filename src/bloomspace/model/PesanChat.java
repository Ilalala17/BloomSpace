package bloomspace.model;

import java.time.LocalDateTime;

/**
 * Model untuk tabel `pesan_chat` (entitas lemah dari `pengajuan_chat`).
 * Setiap pesan memiliki tipe pengirim: "user" atau "admin".
 */
public class PesanChat {

    private int idPesanChat;
    private int idChat;
    private String isiPesan;
    private String tipePengirim; // "user" atau "admin"
    private LocalDateTime waktuKirim;
    private boolean statusBaca;

    public PesanChat() {
        this.waktuKirim = LocalDateTime.now();
    }

    public PesanChat(int idPesanChat, int idChat, String isiPesan, String tipePengirim,
                     LocalDateTime waktuKirim, boolean statusBaca) {
        this.idPesanChat = idPesanChat;
        this.idChat = idChat;
        this.isiPesan = isiPesan;
        this.tipePengirim = tipePengirim;
        this.waktuKirim = waktuKirim;
        this.statusBaca = statusBaca;
    }

    public boolean isDariAdmin() {
        return "admin".equalsIgnoreCase(tipePengirim);
    }

    public int getIdPesanChat() {
        return idPesanChat;
    }

    public void setIdPesanChat(int idPesanChat) {
        this.idPesanChat = idPesanChat;
    }

    public int getIdChat() {
        return idChat;
    }

    public void setIdChat(int idChat) {
        this.idChat = idChat;
    }

    public String getIsiPesan() {
        return isiPesan;
    }

    public void setIsiPesan(String isiPesan) {
        this.isiPesan = isiPesan;
    }

    public String getTipePengirim() {
        return tipePengirim;
    }

    public void setTipePengirim(String tipePengirim) {
        this.tipePengirim = tipePengirim;
    }

    public LocalDateTime getWaktuKirim() {
        return waktuKirim;
    }

    public void setWaktuKirim(LocalDateTime waktuKirim) {
        this.waktuKirim = waktuKirim;
    }

    public boolean isStatusBaca() {
        return statusBaca;
    }

    public void setStatusBaca(boolean statusBaca) {
        this.statusBaca = statusBaca;
    }
}

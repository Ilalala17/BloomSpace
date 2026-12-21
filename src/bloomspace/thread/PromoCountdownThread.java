package bloomspace.thread;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 * Thread latar belakang untuk menghitung sisa waktu promo (Modul 4: Threads).
 * Memperbarui label countdown secara berkala melalui SwingUtilities.invokeLater()
 * agar aman terhadap Event Dispatch Thread (EDT).
 * Saat waktu berakhir, teks berubah menjadi "Promo Habis" dan callback onExpired dijalankan
 * (misalnya untuk memperbarui status promo di tabel UI dan database).
 */
public class PromoCountdownThread extends Thread {

    private final JLabel targetLabel;
    private final String prefixText;
    private final String expiredText;
    private final Runnable onExpired;
    private long remainingSeconds;
    private volatile boolean running = true;

    public PromoCountdownThread(JLabel targetLabel, long durationSeconds) {
        this(
                targetLabel,
                "Promo Musim Bunga  |  Diskon 15% kode BLOOM15  |  Berakhir dalam ",
                "Promo Habis",
                durationSeconds,
                null
        );
    }

    public PromoCountdownThread(JLabel targetLabel, String prefixText, String expiredText, long durationSeconds) {
        this(targetLabel, prefixText, expiredText, durationSeconds, null);
    }

    public PromoCountdownThread(JLabel targetLabel, String prefixText, String expiredText,
                                long durationSeconds, Runnable onExpired) {
        super("BloomSpace-PromoCountdown");
        this.targetLabel = targetLabel;
        this.prefixText = prefixText != null ? prefixText : "";
        this.expiredText = (expiredText == null || expiredText.isBlank()) ? "Promo Habis" : expiredText;
        this.remainingSeconds = Math.max(0, durationSeconds);
        this.onExpired = onExpired;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (running && remainingSeconds >= 0) {
            if (remainingSeconds == 0) {
                break;
            }

            final String displayText = formatCountdown(remainingSeconds);
            SwingUtilities.invokeLater(() -> {
                if (targetLabel != null) {
                    targetLabel.setText(displayText);
                }
            });

            try {
                Thread.sleep(1000);
                remainingSeconds--;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        if (running && remainingSeconds == 0) {
            SwingUtilities.invokeLater(() -> {
                if (targetLabel != null) {
                    targetLabel.setText(expiredText);
                }
                if (onExpired != null) {
                    onExpired.run();
                }
            });
        }
    }

    public static String formatDurasi(long totalSeconds) {
        if (totalSeconds <= 0) {
            return "Promo Habis";
        }
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    private String formatCountdown(long totalSeconds) {
        return prefixText + formatDurasi(totalSeconds);
    }

    public void stopCountdown() {
        running = false;
        interrupt();
    }

    public long getRemainingSeconds() {
        return remainingSeconds;
    }

    public boolean isRunning() {
        return running && isAlive();
    }
}

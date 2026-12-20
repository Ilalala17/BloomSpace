package bloomspace.thread;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 * Thread latar belakang untuk menghitung sisa waktu promo (Modul 4: Threads).
 * Memperbarui label countdown secara berkala melalui SwingUtilities.invokeLater()
 * agar aman terhadap Event Dispatch Thread (EDT) dan berhenti saat promo berakhir.
 */
public class PromoCountdownThread extends Thread {

    private final JLabel targetLabel;
    private final String prefixText;
    private final String expiredText;
    private long remainingSeconds;
    private volatile boolean running = true;

    public PromoCountdownThread(JLabel targetLabel, long durationSeconds) {
        super("BloomSpace-PromoCountdown");
        this.targetLabel = targetLabel;
        this.prefixText = "Promo Musim Bunga  |  Diskon 15% kode BLOOM15  |  Berakhir dalam ";
        this.expiredText = "Promo Musim Bunga telah berakhir. Nantikan penawaran manis berikutnya!";
        this.remainingSeconds = Math.max(0, durationSeconds);
        setDaemon(true);
    }

    public PromoCountdownThread(JLabel targetLabel, String prefixText, String expiredText, long durationSeconds) {
        super("BloomSpace-PromoCountdown");
        this.targetLabel = targetLabel;
        this.prefixText = prefixText;
        this.expiredText = expiredText;
        this.remainingSeconds = Math.max(0, durationSeconds);
        setDaemon(true);
    }

    @Override
    public void run() {
        while (running && remainingSeconds >= 0) {
            final String displayText = formatCountdown(remainingSeconds);
            SwingUtilities.invokeLater(() -> {
                if (targetLabel != null) {
                    targetLabel.setText(displayText);
                }
            });

            if (remainingSeconds == 0) {
                break;
            }

            try {
                Thread.sleep(1000);
                remainingSeconds--;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        if (running && remainingSeconds == 0) {
            SwingUtilities.invokeLater(() -> {
                if (targetLabel != null) {
                    targetLabel.setText(expiredText);
                }
            });
        }
    }

    private String formatCountdown(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return prefixText + String.format("%02d:%02d:%02d", hours, minutes, seconds);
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

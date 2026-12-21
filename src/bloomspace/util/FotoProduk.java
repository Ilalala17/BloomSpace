package bloomspace.util;

import bloomspace.model.Bunga;
import bloomspace.model.BuketJadi;

import java.util.HashMap;
import java.util.Map;

public final class FotoProduk {

    private static final String FOLDER_BUKET = "Assets/Bouquet-jadi/";
    private static final String FOLDER_BUNGA = "Assets/Bouqet-custom/";
    private static final Map<String, String> PETA_BUKET = new HashMap<>();

    static {
        PETA_BUKET.put("pink rose romance", "pink-rose.jpeg");
        PETA_BUKET.put("blush tulip garden", "pink-tulip.jpeg");
        PETA_BUKET.put("soft lily serenity", "pink-lily.jpeg");
        PETA_BUKET.put("lily & rose harmony", "lily-rose.jpeg");
        PETA_BUKET.put("red rose elegance", "Red-Rose.jpeg");
        PETA_BUKET.put("sunflower sunshine", "Sunflower.jpeg");
        PETA_BUKET.put("lavender dream", "lavender.jpeg");
        PETA_BUKET.put("tulip mix pastel", "tulip-mix.jpeg");
        PETA_BUKET.put("mix bloom signature", "mix 1.jpeg");
        PETA_BUKET.put("mix bloom deluxe", "mix 4.png");
    }

    private FotoProduk() {
    }

    public static String fotoBuket(BuketJadi buket) {
        if (buket == null || buket.getNamaBuket() == null) {
            return null;
        }
        String nama = buket.getNamaBuket().toLowerCase();
        String file = PETA_BUKET.get(nama);
        if (file != null) {
            return FOLDER_BUKET + file;
        }
        if (nama.contains("pink") && nama.contains("rose")) {
            return FOLDER_BUKET + "pink-rose.jpeg";
        }
        if (nama.contains("tulip")) {
            return FOLDER_BUKET + "pink-tulip.jpeg";
        }
        if (nama.contains("lily")) {
            return FOLDER_BUKET + "pink-lily.jpeg";
        }
        if (nama.contains("sunflower")) {
            return FOLDER_BUKET + "Sunflower.jpeg";
        }
        if (nama.contains("lavender")) {
            return FOLDER_BUKET + "lavender.jpeg";
        }
        if (nama.contains("red") || nama.contains("merah")) {
            return FOLDER_BUKET + "Red-Rose.jpeg";
        }
        if (nama.contains("mix")) {
            return FOLDER_BUKET + "mix.jpeg";
        }
        return null;
    }

    public static String fotoBunga(Bunga bunga) {
        if (bunga == null) {
            return null;
        }
        String tipe = bunga.getTipeBunga() == null ? "" : bunga.getTipeBunga().toLowerCase();
        String warna = bunga.getWarnaBunga() == null ? "" : bunga.getWarnaBunga().toLowerCase();

        if (tipe.contains("sunflower") || tipe.contains("matahari")) {
            return FOLDER_BUNGA + "sunflower.jpeg";
        }
        if (tipe.contains("mawar")) {
            if (warna.contains("merah")) {
                return FOLDER_BUNGA + "red_rose.jpeg";
            }
            if (warna.contains("putih")) {
                return FOLDER_BUNGA + "white_rose.jpeg";
            }
            return FOLDER_BUNGA + "pink_rose.jpeg";
        }
        if (tipe.contains("tulip")) {
            if (warna.contains("biru")) {
                return FOLDER_BUNGA + "blue_tulip.jpeg";
            }
            if (warna.contains("putih")) {
                return FOLDER_BUNGA + "white_tulip.jpeg";
            }
            return FOLDER_BUNGA + "pink_tulip.jpeg";
        }
        if (tipe.contains("lily")) {
            if (warna.contains("putih")) {
                return FOLDER_BUNGA + "white_lily.jpeg";
            }
            if (warna.contains("kuning")) {
                return FOLDER_BUNGA + "yellow_lily.jpeg";
            }
            return FOLDER_BUNGA + "pink_lily.jpeg";
        }
        if (tipe.contains("anyelir")) {
            if (warna.contains("putih")) {
                return FOLDER_BUNGA + "white_anyelir.jpeg";
            }
            if (warna.contains("kuning")) {
                return FOLDER_BUNGA + "yellow_anyelir.jpeg";
            }
            return FOLDER_BUNGA + "red_anyelir.jpeg";
        }
        return null;
    }
}

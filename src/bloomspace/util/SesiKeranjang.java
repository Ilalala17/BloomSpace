package bloomspace.util;

import bloomspace.model.Keranjang;

public final class SesiKeranjang {

    private static final Keranjang KERANJANG = new Keranjang();

    private SesiKeranjang() {
    }

    public static Keranjang get() {
        return KERANJANG;
    }
}

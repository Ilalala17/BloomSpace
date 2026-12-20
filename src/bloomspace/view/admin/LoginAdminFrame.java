package bloomspace.view.admin;

import bloomspace.view.LoginFrame;
import bloomspace.view.MenuUtamaFrame;

/**
 * Halaman login admin (florist).
 * Membuka LoginFrame langsung pada tab Admin / Florist.
 * Nanti memvalidasi kredensial melalui AdminDAO sebelum membuka DashboardAdminFrame.
 */
public class LoginAdminFrame extends LoginFrame {

    public LoginAdminFrame() {
        super(Role.ADMIN, null);
        setTitle("BloomSpace - Login Admin Florist");
    }

    public LoginAdminFrame(MenuUtamaFrame parentHome) {
        super(Role.ADMIN, parentHome);
        setTitle("BloomSpace - Login Admin Florist");
    }
}

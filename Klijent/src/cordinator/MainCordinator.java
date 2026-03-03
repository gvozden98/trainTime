package cordinator;

import controller.GlavnaFormaController;
import controller.LoginController;
import domain.Korisnik;
import forme.GlavnaForma;
import forme.LoginDialog;

public class MainCordinator {

    private static MainCordinator instance;

    private LoginController loginController;
    private GlavnaFormaController glavnaFormaController;
    private Korisnik ulogovan;

    private MainCordinator() {
    }

    public static MainCordinator getInstance() {
        if (instance == null) {
            instance = new MainCordinator();
        }
        return instance;
    }

    public LoginController getLoginController() {
        return loginController;
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }

    public Korisnik getUlogovan() {
        return ulogovan;
    }

    public void setUlogovan(Korisnik ulogovan) {
        this.ulogovan = ulogovan;
    }

    public GlavnaFormaController getGlavnaFormaController() {
        return glavnaFormaController;
    }

    public void setGlavnaFormaController(GlavnaFormaController glavnaFormaController) {
        this.glavnaFormaController = glavnaFormaController;
    }

    public void otvoriLoginFormu() {
        loginController = new LoginController(new LoginDialog(null, true));
        loginController.otvori();
    }

    public void otvoriGlavnuFormu() {
        glavnaFormaController = new GlavnaFormaController(new GlavnaForma());
        glavnaFormaController.otvoriGlavnuFormu();
    }
}

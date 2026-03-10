package cordinator;

import controller.GlavnaFormaController;
import controller.IzaberiSportskiObjekatController;
import controller.IzaberiTerminController;
import controller.IzaberiTreningController;
import controller.LoginController;
import controller.PlacanjeController;
import domain.Korisnik;
import domain.Rezervacija;
import domain.SportskiObjekat;
import domain.Termin;
import domain.Trening;
import forme.GlavnaForma;
import forme.IzaberiSportskiObjekatDialog;
import forme.IzaberiTerminDialog;
import forme.LoginDialog;
import forme.PlacanjeDialog;
import forme.izaberiTreningDialog;

public class MainCordinator {

    private static MainCordinator instance;

    private LoginController loginController;
    private GlavnaFormaController glavnaFormaController;
    private IzaberiSportskiObjekatController izaberiSportskiObjekatController;
    private IzaberiTreningController izaberiTreningController;
    private IzaberiTerminController izaberiTerminController;
    private PlacanjeController placanjeController;
    private Korisnik ulogovan;
    private SportskiObjekat izabraniSportskiObjekat;
    private Trening izabraniTrening;
    private Termin izabraniTermin;
    private Rezervacija rezervacijaZaIzmenu;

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

    public SportskiObjekat getIzabraniSportskiObjekat() {
        return izabraniSportskiObjekat;
    }

    public void setIzabraniSportskiObjekat(SportskiObjekat izabraniSportskiObjekat) {
        this.izabraniSportskiObjekat = izabraniSportskiObjekat;
    }

    public Trening getIzabraniTrening() {
        return izabraniTrening;
    }

    public void setIzabraniTrening(Trening izabraniTrening) {
        this.izabraniTrening = izabraniTrening;
    }

    public Termin getIzabraniTermin() {
        return izabraniTermin;
    }

    public void setIzabraniTermin(Termin izabraniTermin) {
        this.izabraniTermin = izabraniTermin;
    }

    public Rezervacija getRezervacijaZaIzmenu() {
        return rezervacijaZaIzmenu;
    }

    public void setRezervacijaZaIzmenu(Rezervacija rezervacijaZaIzmenu) {
        this.rezervacijaZaIzmenu = rezervacijaZaIzmenu;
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

    public void otvoriIzaberiSportskiObjekatDialog() {
        izaberiSportskiObjekatController = new IzaberiSportskiObjekatController(
                new IzaberiSportskiObjekatDialog(glavnaFormaController.getGlavnaForma(), true)
        );
        izaberiSportskiObjekatController.otvori();
    }

    public void otvoriIzaberiTreningDialog() {
        izaberiTreningController = new IzaberiTreningController(
                new izaberiTreningDialog(glavnaFormaController.getGlavnaForma(), true)
        );
        izaberiTreningController.otvori();
    }

    public void otvoriIzaberiTerminDialog() {
        izaberiTerminController = new IzaberiTerminController(
                new IzaberiTerminDialog(glavnaFormaController.getGlavnaForma(), true)
        );
        izaberiTerminController.otvori();
    }

    public void otvoriPlacanjeDialog() {
        placanjeController = new PlacanjeController(
                new PlacanjeDialog(glavnaFormaController.getGlavnaForma(), true)
        );
        placanjeController.otvori();
    }
}

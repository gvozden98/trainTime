package komunikacija;

import domain.Korisnik;
import domain.Termin;
import java.io.Serializable;

public class KreirajRezervacijuRequest implements Serializable {

    private Termin termin;
    private Korisnik korisnik;
    private boolean placanjeOnline;

    public KreirajRezervacijuRequest() {
    }

    public KreirajRezervacijuRequest(Termin termin, Korisnik korisnik, boolean placanjeOnline) {
        this.termin = termin;
        this.korisnik = korisnik;
        this.placanjeOnline = placanjeOnline;
    }

    public Termin getTermin() {
        return termin;
    }

    public void setTermin(Termin termin) {
        this.termin = termin;
    }

    public Korisnik getKorisnik() {
        return korisnik;
    }

    public void setKorisnik(Korisnik korisnik) {
        this.korisnik = korisnik;
    }

    public boolean isPlacanjeOnline() {
        return placanjeOnline;
    }

    public void setPlacanjeOnline(boolean placanjeOnline) {
        this.placanjeOnline = placanjeOnline;
    }
}

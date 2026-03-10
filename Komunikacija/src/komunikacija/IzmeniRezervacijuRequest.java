package komunikacija;

import domain.Rezervacija;
import domain.Termin;
import java.io.Serializable;

public class IzmeniRezervacijuRequest implements Serializable {

    private Rezervacija staraRezervacija;
    private Termin noviTermin;

    public IzmeniRezervacijuRequest() {
    }

    public IzmeniRezervacijuRequest(Rezervacija staraRezervacija, Termin noviTermin) {
        this.staraRezervacija = staraRezervacija;
        this.noviTermin = noviTermin;
    }

    public Rezervacija getStaraRezervacija() {
        return staraRezervacija;
    }

    public void setStaraRezervacija(Rezervacija staraRezervacija) {
        this.staraRezervacija = staraRezervacija;
    }

    public Termin getNoviTermin() {
        return noviTermin;
    }

    public void setNoviTermin(Termin noviTermin) {
        this.noviTermin = noviTermin;
    }
}

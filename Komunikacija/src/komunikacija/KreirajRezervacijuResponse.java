package komunikacija;

import domain.Racun;
import domain.Rezervacija;
import domain.StavkaRacuna;
import java.io.Serializable;

public class KreirajRezervacijuResponse implements Serializable {

    private Rezervacija rezervacija;
    private Racun racun;
    private StavkaRacuna stavkaRacuna;

    public KreirajRezervacijuResponse() {
    }

    public KreirajRezervacijuResponse(Rezervacija rezervacija, Racun racun, StavkaRacuna stavkaRacuna) {
        this.rezervacija = rezervacija;
        this.racun = racun;
        this.stavkaRacuna = stavkaRacuna;
    }

    public Rezervacija getRezervacija() {
        return rezervacija;
    }

    public void setRezervacija(Rezervacija rezervacija) {
        this.rezervacija = rezervacija;
    }

    public Racun getRacun() {
        return racun;
    }

    public void setRacun(Racun racun) {
        this.racun = racun;
    }

    public StavkaRacuna getStavkaRacuna() {
        return stavkaRacuna;
    }

    public void setStavkaRacuna(StavkaRacuna stavkaRacuna) {
        this.stavkaRacuna = stavkaRacuna;
    }
}

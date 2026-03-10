package so;

import domain.AbstractDomainObject;
import domain.Korisnik;
import domain.Rezervacija;
import domain.SportskiObjekat;
import domain.Termin;
import domain.Trening;
import java.util.ArrayList;
import java.util.List;

public class SONadjiRezervacijeZaKorisnika extends AbstractSO {

    private List<Rezervacija> rezervacije;

    @Override
    protected void executeOperation(Object object) throws Exception {
        Korisnik korisnik = (Korisnik) object;
        rezervacije = new ArrayList<>();

        String uslov = "WHERE korisnik_id=" + korisnik.getId()
                + " AND status IN ('NA_CEKANJU','POTVRDJENA','ZAVRSENA','OCENJENA')"
                + " ORDER BY kreirano_u DESC";
        List<AbstractDomainObject> rezultat = broker.getAll(new Rezervacija(), uslov);

        for (AbstractDomainObject ado : rezultat) {
            Rezervacija rezervacija = (Rezervacija) ado;
            rezervacija.setKorisnik(korisnik);

            Termin termin = ucitajTermin(rezervacija.getTermin().getId());
            SportskiObjekat sportskiObjekat = ucitajSportskiObjekat(termin.getSportskiObjekat().getId());
            Trening trening = ucitajTrening(termin.getTrening().getId());

            termin.setSportskiObjekat(sportskiObjekat);
            termin.setTrening(trening);
            rezervacija.setTermin(termin);

            rezervacije.add(rezervacija);
        }
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof Korisnik)) {
            throw new Exception("Sistem ne moze da pronadje rezervacije korisnika.");
        }

        Korisnik korisnik = (Korisnik) object;
        if (korisnik.getId() == null) {
            throw new Exception("Sistem ne moze da pronadje rezervacije bez korisnika.");
        }
    }

    public List<Rezervacija> getRezervacije() {
        return rezervacije;
    }

    private Termin ucitajTermin(Long terminId) throws Exception {
        List<AbstractDomainObject> termini = broker.getAll(new Termin(), "WHERE id=" + terminId);
        if (termini.isEmpty()) {
            throw new Exception("Sistem ne moze da ucita termin rezervacije.");
        }
        return (Termin) termini.get(0);
    }

    private SportskiObjekat ucitajSportskiObjekat(Long sportskiObjekatId) throws Exception {
        List<AbstractDomainObject> objekti = broker.getAll(new SportskiObjekat(), "WHERE id=" + sportskiObjekatId);
        if (objekti.isEmpty()) {
            throw new Exception("Sistem ne moze da ucita sportski objekat rezervacije.");
        }
        return (SportskiObjekat) objekti.get(0);
    }

    private Trening ucitajTrening(Long treningId) throws Exception {
        List<AbstractDomainObject> treninzi = broker.getAll(new Trening(), "WHERE id=" + treningId);
        if (treninzi.isEmpty()) {
            throw new Exception("Sistem ne moze da ucita trening rezervacije.");
        }
        return (Trening) treninzi.get(0);
    }
}

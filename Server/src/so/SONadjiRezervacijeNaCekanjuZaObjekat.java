package so;

import domain.AbstractDomainObject;
import domain.Administrator;
import domain.Korisnik;
import domain.Rezervacija;
import domain.SportskiObjekat;
import domain.Termin;
import domain.Trening;
import java.util.ArrayList;
import java.util.List;

public class SONadjiRezervacijeNaCekanjuZaObjekat extends AbstractSO {

    private List<Rezervacija> rezervacije;

    @Override
    protected void executeOperation(Object object) throws Exception {
        Administrator administrator = (Administrator) object;
        Long sportskiObjekatId = administrator.getSportskiObjekat().getId();
        rezervacije = new ArrayList<>();

        String uslov = "WHERE status='NA_CEKANJU'"
                + " AND termin_id IN (SELECT id FROM termin WHERE objekat_id=" + sportskiObjekatId + ")"
                + " ORDER BY kreirano_u DESC";
        List<AbstractDomainObject> rezultat = broker.getAll(new Rezervacija(), uslov);

        SportskiObjekat sportskiObjekat = ucitajSportskiObjekat(sportskiObjekatId);
        for (AbstractDomainObject ado : rezultat) {
            Rezervacija rezervacija = (Rezervacija) ado;

            Termin termin = ucitajTermin(rezervacija.getTermin().getId());
            Trening trening = ucitajTrening(termin.getTrening().getId());
            Korisnik korisnik = ucitajKorisnika(rezervacija.getKorisnik().getId());

            termin.setSportskiObjekat(sportskiObjekat);
            termin.setTrening(trening);
            rezervacija.setTermin(termin);
            rezervacija.setKorisnik(korisnik);

            rezervacije.add(rezervacija);
        }
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof Administrator)) {
            throw new Exception("Sistem ne moze da pronadje rezervacije na cekanju.");
        }

        Administrator administrator = (Administrator) object;
        if (administrator.getId() == null
                || administrator.getSportskiObjekat() == null
                || administrator.getSportskiObjekat().getId() == null) {
            throw new Exception("Sistem ne moze da pronadje rezervacije bez administratora.");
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
            throw new Exception("Sistem ne moze da ucita sportski objekat administratora.");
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

    private Korisnik ucitajKorisnika(Long korisnikId) throws Exception {
        List<AbstractDomainObject> korisnici = broker.getAll(new Korisnik(), "WHERE id=" + korisnikId);
        if (korisnici.isEmpty()) {
            throw new Exception("Sistem ne moze da ucita korisnika rezervacije.");
        }
        return (Korisnik) korisnici.get(0);
    }
}

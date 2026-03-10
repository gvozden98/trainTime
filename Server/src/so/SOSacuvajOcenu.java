package so;

import domain.AbstractDomainObject;
import domain.Korisnik;
import domain.Ocena;
import domain.Rezervacija;
import domain.SportskiObjekat;
import domain.Termin;
import enums.StatusRezervacije;
import enums.TipOcene;
import java.time.LocalDateTime;
import java.util.List;

public class SOSacuvajOcenu extends AbstractSO {

    @Override
    protected void executeOperation(Object object) throws Exception {
        Ocena zahtev = (Ocena) object;

        Rezervacija rezervacija = ucitajRezervaciju(zahtev.getRezervacija().getId());
        if (rezervacija.getStatusRezervacije() != StatusRezervacije.ZAVRSENA) {
            throw new Exception("Moguce je oceniti samo zavrsenu rezervaciju.");
        }

        if (!rezervacija.getKorisnik().getId().equals(zahtev.getKorisnik().getId())) {
            throw new Exception("Nije dozvoljeno ocenjivanje tudje rezervacije.");
        }

        if (vecPostojiOcena(rezervacija.getId())) {
            throw new Exception("Rezervacija je vec ocenjena.");
        }

        Termin termin = ucitajTermin(rezervacija.getTermin().getId());

        Ocena ocenaZaCuvanje = new Ocena();
        ocenaZaCuvanje.setRezervacija(rezervacija);
        ocenaZaCuvanje.setTipOcene(TipOcene.KORISNIK_OBJEKAT);

        SportskiObjekat sportskiObjekat = new SportskiObjekat();
        sportskiObjekat.setId(termin.getSportskiObjekat().getId());
        ocenaZaCuvanje.setSportskiObjekat(sportskiObjekat);

        Korisnik korisnik = new Korisnik();
        korisnik.setId(rezervacija.getKorisnik().getId());
        ocenaZaCuvanje.setKorisnik(korisnik);

        ocenaZaCuvanje.setVrednost(zahtev.getVrednost());
        ocenaZaCuvanje.setKomentar(zahtev.getKomentar() == null ? "" : zahtev.getKomentar());
        ocenaZaCuvanje.setVremeKreiranja(LocalDateTime.now());

        broker.add(ocenaZaCuvanje);

        rezervacija.setStatusRezervacije(StatusRezervacije.OCENJENA);
        broker.edit(rezervacija);
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (!(object instanceof Ocena)) {
            throw new Exception("Sistem ne moze da sacuva ocenu.");
        }

        Ocena ocena = (Ocena) object;
        if (ocena.getRezervacija() == null || ocena.getRezervacija().getId() == null) {
            throw new Exception("Nije izabrana rezervacija za ocenjivanje.");
        }
        if (ocena.getKorisnik() == null || ocena.getKorisnik().getId() == null) {
            throw new Exception("Nije poznat korisnik koji ocenjuje.");
        }
        if (ocena.getVrednost() == null || ocena.getVrednost() < 1 || ocena.getVrednost() > 5) {
            throw new Exception("Ocena mora biti u opsegu od 1 do 5.");
        }
    }

    private Rezervacija ucitajRezervaciju(Long rezervacijaId) throws Exception {
        List<AbstractDomainObject> rezultat = broker.getAll(new Rezervacija(), "WHERE id=" + rezervacijaId);
        if (rezultat.isEmpty()) {
            throw new Exception("Rezervacija ne postoji.");
        }
        return (Rezervacija) rezultat.get(0);
    }

    private Termin ucitajTermin(Long terminId) throws Exception {
        List<AbstractDomainObject> rezultat = broker.getAll(new Termin(), "WHERE id=" + terminId);
        if (rezultat.isEmpty()) {
            throw new Exception("Termin rezervacije ne postoji.");
        }
        return (Termin) rezultat.get(0);
    }

    private boolean vecPostojiOcena(Long rezervacijaId) throws Exception {
        String uslov = "WHERE rezervacija_id=" + rezervacijaId + " AND tip='" + TipOcene.KORISNIK_OBJEKAT + "'";
        return !broker.getAll(new Ocena(), uslov).isEmpty();
    }
}

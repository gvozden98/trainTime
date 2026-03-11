package so;

import domain.AbstractDomainObject;
import domain.Administrator;
import domain.Rezervacija;
import domain.Termin;
import enums.StatusRezervacije;
import java.util.List;

public class SOOdobriRezervaciju extends AbstractSO {

    @Override
    protected void executeOperation(Object object) throws Exception {
        Rezervacija zahtev = (Rezervacija) object;
        Rezervacija rezervacija = ucitajRezervaciju(zahtev.getId());

        if (rezervacija.getStatusRezervacije() != StatusRezervacije.NA_CEKANJU) {
            throw new Exception("Moguce je odobriti samo rezervaciju koja je na cekanju.");
        }

        proveriPravoAdministratora(rezervacija.getTermin(), zahtev.getAdministrator());

        rezervacija.setStatusRezervacije(StatusRezervacije.POTVRDJENA);
        rezervacija.setAdministrator(zahtev.getAdministrator());
        rezervacija.setRazlogOdbijanja(null);
        broker.edit(rezervacija);
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof Rezervacija)) {
            throw new Exception("Sistem ne moze da odobri rezervaciju.");
        }

        Rezervacija rezervacija = (Rezervacija) object;
        if (rezervacija.getId() == null) {
            throw new Exception("Nije izabrana rezervacija za odobravanje.");
        }
        if (rezervacija.getAdministrator() == null
                || rezervacija.getAdministrator().getId() == null
                || rezervacija.getAdministrator().getSportskiObjekat() == null
                || rezervacija.getAdministrator().getSportskiObjekat().getId() == null) {
            throw new Exception("Nije poznat administrator koji odobrava rezervaciju.");
        }
    }

    private Rezervacija ucitajRezervaciju(Long rezervacijaId) throws Exception {
        List<AbstractDomainObject> rezultat = broker.getAll(new Rezervacija(), "WHERE id=" + rezervacijaId);
        if (rezultat.isEmpty()) {
            throw new Exception("Rezervacija ne postoji.");
        }

        return (Rezervacija) rezultat.get(0);
    }

    private void proveriPravoAdministratora(Termin terminRezervacije, Administrator administrator) throws Exception {
        if (terminRezervacije == null || terminRezervacije.getId() == null) {
            throw new Exception("Rezervacija nema validan termin.");
        }

        List<AbstractDomainObject> termini = broker.getAll(new Termin(), "WHERE id=" + terminRezervacije.getId());
        if (termini.isEmpty()) {
            throw new Exception("Termin rezervacije ne postoji.");
        }

        Termin termin = (Termin) termini.get(0);
        Long idObjektaAdmina = administrator.getSportskiObjekat().getId();
        if (termin.getSportskiObjekat() == null
                || termin.getSportskiObjekat().getId() == null
                || !termin.getSportskiObjekat().getId().equals(idObjektaAdmina)) {
            throw new Exception("Nije dozvoljeno odobravanje rezervacije za tudji objekat.");
        }
    }
}

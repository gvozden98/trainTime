package so;

import domain.AbstractDomainObject;
import domain.Administrator;
import domain.Rezervacija;
import domain.Termin;
import enums.StatusRezervacije;
import java.util.List;

public class SOOdbijRezervaciju extends AbstractSO {

    @Override
    protected void executeOperation(Object object) throws Exception {
        Rezervacija zahtev = (Rezervacija) object;
        Rezervacija rezervacija = ucitajRezervaciju(zahtev.getId());

        if (rezervacija.getStatusRezervacije() != StatusRezervacije.NA_CEKANJU) {
            throw new Exception("Moguce je odbiti samo rezervaciju koja je na cekanju.");
        }

        proveriPravoAdministratora(rezervacija.getTermin(), zahtev.getAdministrator());

        String razlog = zahtev.getRazlogOdbijanja();
        if (razlog == null || razlog.trim().isEmpty()) {
            razlog = "Administrator odbio rezervaciju";
        } else {
            razlog = razlog.trim();
        }

        rezervacija.setStatusRezervacije(StatusRezervacije.ODBIJENA);
        rezervacija.setAdministrator(zahtev.getAdministrator());
        rezervacija.setRazlogOdbijanja(razlog);
        broker.edit(rezervacija);
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof Rezervacija)) {
            throw new Exception("Sistem ne moze da odbije rezervaciju.");
        }

        Rezervacija rezervacija = (Rezervacija) object;
        if (rezervacija.getId() == null) {
            throw new Exception("Nije izabrana rezervacija za odbijanje.");
        }
        if (rezervacija.getAdministrator() == null
                || rezervacija.getAdministrator().getId() == null
                || rezervacija.getAdministrator().getSportskiObjekat() == null
                || rezervacija.getAdministrator().getSportskiObjekat().getId() == null) {
            throw new Exception("Nije poznat administrator koji odbija rezervaciju.");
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
            throw new Exception("Nije dozvoljeno odbijanje rezervacije za tudji objekat.");
        }
    }
}

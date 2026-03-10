package so;

import domain.AbstractDomainObject;
import domain.Rezervacija;
import enums.StatusRezervacije;
import java.util.List;

public class SOOtkaziRezervaciju extends AbstractSO {

    @Override
    protected void executeOperation(Object object) throws Exception {
        Rezervacija zahtev = (Rezervacija) object;
        Rezervacija rezervacija = ucitajRezervaciju(zahtev.getId());

        if (!rezervacija.getKorisnik().getId().equals(zahtev.getKorisnik().getId())) {
            throw new Exception("Nije dozvoljeno otkazivanje tudje rezervacije.");
        }

        if (rezervacija.getStatusRezervacije() != StatusRezervacije.NA_CEKANJU
                && rezervacija.getStatusRezervacije() != StatusRezervacije.POTVRDJENA) {
            throw new Exception("Moguce je otkazati samo aktivnu rezervaciju.");
        }

        rezervacija.setStatusRezervacije(StatusRezervacije.ODBIJENA);
        rezervacija.setRazlogOdbijanja("Korisnik otkazao");
        rezervacija.setAdministrator(null);
        broker.edit(rezervacija);
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof Rezervacija)) {
            throw new Exception("Sistem ne moze da otkaze rezervaciju.");
        }

        Rezervacija rezervacija = (Rezervacija) object;
        if (rezervacija.getId() == null) {
            throw new Exception("Nije izabrana rezervacija za otkazivanje.");
        }
        if (rezervacija.getKorisnik() == null || rezervacija.getKorisnik().getId() == null) {
            throw new Exception("Nije poznat korisnik koji otkazuje rezervaciju.");
        }
    }

    private Rezervacija ucitajRezervaciju(Long rezervacijaId) throws Exception {
        List<AbstractDomainObject> rezultat = broker.getAll(new Rezervacija(), "WHERE id=" + rezervacijaId);
        if (rezultat.isEmpty()) {
            throw new Exception("Rezervacija ne postoji.");
        }

        return (Rezervacija) rezultat.get(0);
    }
}

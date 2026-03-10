package so;

import domain.AbstractDomainObject;
import domain.Korisnik;
import domain.Rezervacija;
import enums.StatusRezervacije;
import java.util.List;

public class SOOznaciZavrseneRezervacije extends AbstractSO {

    @Override
    protected void executeOperation(Object object) throws Exception {
        Korisnik korisnik = (Korisnik) object;

        String uslov = "WHERE korisnik_id=" + korisnik.getId()
                + " AND status IN ('NA_CEKANJU','POTVRDJENA')"
                + " AND termin_id IN (SELECT id FROM termin WHERE kraj <= NOW())";

        List<AbstractDomainObject> rezultat = broker.getAll(new Rezervacija(), uslov);
        for (AbstractDomainObject ado : rezultat) {
            Rezervacija rezervacija = (Rezervacija) ado;
            rezervacija.setStatusRezervacije(StatusRezervacije.ZAVRSENA);
            broker.edit(rezervacija);
        }
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (!(object instanceof Korisnik)) {
            throw new Exception("Sistem ne moze da osvezi statuse rezervacija.");
        }

        Korisnik korisnik = (Korisnik) object;
        if (korisnik.getId() == null) {
            throw new Exception("Sistem ne moze da osvezi statuse bez korisnika.");
        }
    }
}

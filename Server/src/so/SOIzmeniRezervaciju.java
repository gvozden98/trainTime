package so;

import domain.AbstractDomainObject;
import domain.Rezervacija;
import domain.Termin;
import enums.StatusRezervacije;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.List;
import komunikacija.IzmeniRezervacijuRequest;

public class SOIzmeniRezervaciju extends AbstractSO {

    @Override
    protected void executeOperation(Object object) throws Exception {
        IzmeniRezervacijuRequest zahtev = (IzmeniRezervacijuRequest) object;

        Rezervacija staraRezervacija = ucitajRezervaciju(zahtev.getStaraRezervacija().getId());
        Long korisnikId = zahtev.getStaraRezervacija().getKorisnik().getId();
        if (staraRezervacija.getKorisnik() == null
                || staraRezervacija.getKorisnik().getId() == null
                || !staraRezervacija.getKorisnik().getId().equals(korisnikId)) {
            throw new Exception("Nije dozvoljena izmena tudje rezervacije.");
        }

        Termin noviTermin = ucitajTermin(zahtev.getNoviTermin().getId());
        if (staraRezervacija.getTermin() != null
                && staraRezervacija.getTermin().getId() != null
                && staraRezervacija.getTermin().getId().equals(noviTermin.getId())) {
            throw new Exception("Izabran je isti termin. Nema izmene.");
        }

        if (staraRezervacija.getStatusRezervacije() != StatusRezervacije.NA_CEKANJU
                && staraRezervacija.getStatusRezervacije() != StatusRezervacije.POTVRDJENA) {
            throw new Exception("Moguce je izmeniti samo aktivnu rezervaciju.");
        }

        proveriKapacitetTermina(noviTermin.getId());

        Rezervacija novaRezervacija = new Rezervacija();
        novaRezervacija.setTermin(noviTermin);
        novaRezervacija.setKorisnik(staraRezervacija.getKorisnik());
        novaRezervacija.setStatusRezervacije(StatusRezervacije.NA_CEKANJU);
        novaRezervacija.setKreiranoU(LocalDateTime.now());
        novaRezervacija.setAdministrator(null);
        novaRezervacija.setRazlogOdbijanja(null);
        sacuvajRezervaciju(novaRezervacija);

        staraRezervacija.setStatusRezervacije(StatusRezervacije.ODBIJENA);
        staraRezervacija.setRazlogOdbijanja("Korisnik izmenio termin");
        staraRezervacija.setAdministrator(null);
        broker.edit(staraRezervacija);
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof IzmeniRezervacijuRequest)) {
            throw new Exception("Sistem ne moze da izmeni rezervaciju.");
        }

        IzmeniRezervacijuRequest zahtev = (IzmeniRezervacijuRequest) object;
        if (zahtev.getStaraRezervacija() == null || zahtev.getStaraRezervacija().getId() == null) {
            throw new Exception("Nije izabrana rezervacija za izmenu.");
        }
        if (zahtev.getStaraRezervacija().getKorisnik() == null
                || zahtev.getStaraRezervacija().getKorisnik().getId() == null) {
            throw new Exception("Nije poznat korisnik koji menja rezervaciju.");
        }
        if (zahtev.getNoviTermin() == null || zahtev.getNoviTermin().getId() == null) {
            throw new Exception("Nije izabran novi termin.");
        }
    }

    private Rezervacija ucitajRezervaciju(Long rezervacijaId) throws Exception {
        List<AbstractDomainObject> rezervacije = broker.getAll(new Rezervacija(), "WHERE id=" + rezervacijaId);
        if (rezervacije.isEmpty()) {
            throw new Exception("Rezervacija ne postoji.");
        }
        return (Rezervacija) rezervacije.get(0);
    }

    private Termin ucitajTermin(Long terminId) throws Exception {
        List<AbstractDomainObject> termini = broker.getAll(new Termin(), "WHERE id=" + terminId);
        if (termini.isEmpty()) {
            throw new Exception("Izabrani termin ne postoji.");
        }
        return (Termin) termini.get(0);
    }

    private void proveriKapacitetTermina(Long terminId) throws Exception {
        Termin termin = ucitajTermin(terminId);
        String uslov = "WHERE termin_id='" + terminId + "' AND status IN ('NA_CEKANJU','POTVRDJENA')";
        int brojAktivnihRezervacija = broker.getAll(new Rezervacija(), uslov).size();

        if (brojAktivnihRezervacija >= termin.getKapacitet()) {
            throw new Exception("Termin je popunjen. Izaberite drugi termin.");
        }
    }

    private void sacuvajRezervaciju(Rezervacija rezervacija) throws Exception {
        PreparedStatement ps = broker.add(rezervacija);
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                rezervacija.setId(rs.getLong(1));
            } else {
                throw new Exception("Sistem ne moze da sacuva novu rezervaciju.");
            }
        }
    }
}

package so;

import domain.AbstractDomainObject;
import domain.Racun;
import domain.Rezervacija;
import domain.StavkaRacuna;
import domain.Termin;
import enums.NacinPlacanja;
import enums.StatusRacuna;
import enums.StatusRezervacije;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import komunikacija.KreirajRezervacijuRequest;
import komunikacija.KreirajRezervacijuResponse;

public class SOKreirajRacun extends AbstractSO {

    private KreirajRezervacijuResponse response;

    @Override
    protected void executeOperation(Object object) throws Exception {
        KreirajRezervacijuRequest request = (KreirajRezervacijuRequest) object;
        LocalDateTime sada = LocalDateTime.now();
        proveriKapacitetTermina(request.getTermin().getId());

        Rezervacija rezervacija = new Rezervacija();
        rezervacija.setTermin(request.getTermin());
        rezervacija.setKorisnik(request.getKorisnik());
        rezervacija.setStatusRezervacije(StatusRezervacije.NA_CEKANJU);
        rezervacija.setKreiranoU(sada);
        rezervacija.setAdministrator(null);
        rezervacija.setRazlogOdbijanja(null);
        sacuvajRezervaciju(rezervacija);

        Racun racun = new Racun();
        racun.setRezervacija(rezervacija);
        racun.setBrojRacuna(generisiBrojRacuna());
        racun.setUkupanIznos(request.getTermin().getCena());
        racun.setStatusRacuna(StatusRacuna.PLACEN);
        racun.setVremeKreiranja(sada);
        sacuvajRacun(racun);

        StavkaRacuna stavkaRacuna = new StavkaRacuna();
        stavkaRacuna.setRacun(racun);
        stavkaRacuna.setRb(1);
        stavkaRacuna.setOpis("Rezervacija termina #" + request.getTermin().getId());
        stavkaRacuna.setIznos(request.getTermin().getCena());
        stavkaRacuna.setNacinPlacanja(request.isPlacanjeOnline() ? NacinPlacanja.ONLINE : NacinPlacanja.U_OBJEKTU);
        stavkaRacuna.setPopust(0.0);
        sacuvajStavkuRacuna(stavkaRacuna);

        response = new KreirajRezervacijuResponse(rezervacija, racun, stavkaRacuna);
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof KreirajRezervacijuRequest)) {
            throw new Exception("Sistem ne moze da kreira rezervaciju.");
        }

        KreirajRezervacijuRequest request = (KreirajRezervacijuRequest) object;
        if (request.getKorisnik() == null || request.getKorisnik().getId() == null) {
            throw new Exception("Korisnik nije izabran.");
        }
        if (request.getTermin() == null || request.getTermin().getId() == null) {
            throw new Exception("Termin nije izabran.");
        }
    }

    public KreirajRezervacijuResponse getResponse() {
        return response;
    }

    private void sacuvajRezervaciju(Rezervacija rezervacija) throws Exception {
        PreparedStatement ps = broker.add(rezervacija);
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                rezervacija.setId(rs.getLong(1));
            } else {
                throw new Exception("Sistem ne moze da sacuva rezervaciju.");
            }
        }
    }

    private void sacuvajRacun(Racun racun) throws Exception {
        PreparedStatement ps = broker.add(racun);
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                racun.setId(rs.getLong(1));
            } else {
                throw new Exception("Sistem ne moze da sacuva racun.");
            }
        }
    }

    private void sacuvajStavkuRacuna(StavkaRacuna stavkaRacuna) throws Exception {
        PreparedStatement ps = broker.add(stavkaRacuna);
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                stavkaRacuna.setId(rs.getLong(1));
            } else {
                throw new Exception("Sistem ne moze da sacuva stavku racuna.");
            }
        }
    }

    private String generisiBrojRacuna() throws Exception {
        int godina = LocalDate.now().getYear();
        String prefiks = "R-" + godina + "-";
        String uslov = "WHERE broj_racuna LIKE '" + prefiks + "%'";

        List<AbstractDomainObject> racuniAdo = broker.getAll(new Racun(), uslov);
        int maxSekvenca = 0;
        for (AbstractDomainObject ado : racuniAdo) {
            Racun racun = (Racun) ado;
            String brojRacuna = racun.getBrojRacuna();
            if (brojRacuna == null || !brojRacuna.startsWith(prefiks)) {
                continue;
            }

            String sekvencaTekst = brojRacuna.substring(prefiks.length());
            try {
                int sekvenca = Integer.parseInt(sekvencaTekst);
                if (sekvenca > maxSekvenca) {
                    maxSekvenca = sekvenca;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        int sledecaSekvenca = maxSekvenca + 1;
        return prefiks + String.format("%04d", sledecaSekvenca);
    }

    private void proveriKapacitetTermina(Long terminId) throws Exception {
        Termin termin = ucitajTermin(terminId);
        String uslov = "WHERE termin_id='" + terminId + "' AND status IN ('NA_CEKANJU','POTVRDJENA')";
        int brojAktivnihRezervacija = broker.getAll(new Rezervacija(), uslov).size();

        if (brojAktivnihRezervacija >= termin.getKapacitet()) {
            throw new Exception("Termin je popunjen. Izaberite drugi termin.");
        }
    }

    private Termin ucitajTermin(Long terminId) throws Exception {
        String uslov = "WHERE id='" + terminId + "'";
        List<AbstractDomainObject> termini = broker.getAll(new Termin(), uslov);

        if (termini.isEmpty()) {
            throw new Exception("Izabrani termin ne postoji.");
        }

        return (Termin) termini.get(0);
    }
}

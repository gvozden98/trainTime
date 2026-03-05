package so;

import domain.AbstractDomainObject;
import domain.Ocena;
import domain.SportskiObjekat;
import enums.TipOcene;
import java.util.ArrayList;
import java.util.List;

public class SONadjiSportskeObj extends AbstractSO {

    private List<SportskiObjekat> sportskiObjekti;

    @Override
    protected void executeOperation(Object object) throws Exception {
        SportskiObjekat kriterijum = (SportskiObjekat) object;
        sportskiObjekti = new ArrayList<>();

        String uslov = kreirajUslov(kriterijum);
        List<AbstractDomainObject> rezultatPretrage = broker.getAll(kriterijum, uslov);

        for (AbstractDomainObject ado : rezultatPretrage) {
            SportskiObjekat sportskiObjekat = (SportskiObjekat) ado;
            sportskiObjekat.setOcena(izracunajOcenuObjekta(sportskiObjekat.getId()));
            sportskiObjekti.add(sportskiObjekat);
        }
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof SportskiObjekat)) {
            throw new Exception("Sistem ne moze da pronadje sportske objekte.");
        }
    }

    public List<SportskiObjekat> getSportskiObjekti() {
        return sportskiObjekti;
    }

    private String kreirajUslov(SportskiObjekat kriterijum) {
        List<String> uslovi = new ArrayList<>();

        if (kriterijum.getNaziv() != null && !kriterijum.getNaziv().trim().isEmpty()) {
            uslovi.add("LOWER(naziv) LIKE '%" + escapeSql(kriterijum.getNaziv().trim().toLowerCase()) + "%'");
        }

        if (kriterijum.getAdresa() != null && !kriterijum.getAdresa().trim().isEmpty()) {
            uslovi.add("LOWER(adresa) LIKE '%" + escapeSql(kriterijum.getAdresa().trim().toLowerCase()) + "%'");
        }

        if (kriterijum.getOpis() != null && !kriterijum.getOpis().trim().isEmpty()) {
            uslovi.add("LOWER(opis) LIKE '%" + escapeSql(kriterijum.getOpis().trim().toLowerCase()) + "%'");
        }

        if (uslovi.isEmpty()) {
            return "";
        }

        return "WHERE " + String.join(" AND ", uslovi);
    }

    private Ocena izracunajOcenuObjekta(Long sportskiObjekatId) throws Exception {
        String uslov = "WHERE tip='" + TipOcene.KORISNIK_OBJEKAT + "' AND objekat_id=" + sportskiObjekatId;
        List<AbstractDomainObject> oceneAdo = broker.getAll(new Ocena(), uslov);

        Ocena agregiranaOcena = new Ocena();
        agregiranaOcena.setTipOcene(TipOcene.KORISNIK_OBJEKAT);

        SportskiObjekat sportskiObjekat = new SportskiObjekat();
        sportskiObjekat.setId(sportskiObjekatId);
        agregiranaOcena.setSportskiObjekat(sportskiObjekat);

        if (oceneAdo.isEmpty()) {
            agregiranaOcena.setVrednost(0.0);
            return agregiranaOcena;
        }

        double zbir = 0.0;
        int brojOcena = 0;

        for (AbstractDomainObject ado : oceneAdo) {
            Ocena ocena = (Ocena) ado;
            if (ocena.getVrednost() != null) {
                zbir += ocena.getVrednost();
                brojOcena++;
            }
        }

        agregiranaOcena.setVrednost(brojOcena == 0 ? 0.0 : zbir / brojOcena);
        return agregiranaOcena;
    }

    private String escapeSql(String vrednost) {
        return vrednost.replace("'", "''");
    }
}

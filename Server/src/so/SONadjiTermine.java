package so;

import domain.AbstractDomainObject;
import domain.Termin;
import java.util.ArrayList;
import java.util.List;

public class SONadjiTermine extends AbstractSO {

    private List<Termin> termini;

    @Override
    protected void executeOperation(Object object) throws Exception {
        Termin kriterijum = (Termin) object;
        termini = new ArrayList<>();

        String uslov = "WHERE objekat_id=" + kriterijum.getSportskiObjekat().getId()
                + " AND trening_id=" + kriterijum.getTrening().getId()
                + " ORDER BY pocetak";

        List<AbstractDomainObject> rezultat = broker.getAll(new Termin(), uslov);
        for (AbstractDomainObject ado : rezultat) {
            Termin termin = (Termin) ado;
            termin.setSportskiObjekat(kriterijum.getSportskiObjekat());
            termin.setTrening(kriterijum.getTrening());
            termini.add(termin);
        }
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof Termin)) {
            throw new Exception("Sistem ne moze da pronadje termine.");
        }
        Termin kriterijum = (Termin) object;
        if (kriterijum.getSportskiObjekat() == null || kriterijum.getSportskiObjekat().getId() == null) {
            throw new Exception("Sistem ne moze da pronadje termine bez sportskog objekta.");
        }
        if (kriterijum.getTrening() == null || kriterijum.getTrening().getId() == null) {
            throw new Exception("Sistem ne moze da pronadje termine bez treninga.");
        }
    }

    public List<Termin> getTermini() {
        return termini;
    }
}

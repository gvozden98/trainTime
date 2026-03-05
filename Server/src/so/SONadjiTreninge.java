package so;

import domain.AbstractDomainObject;
import domain.SportskiObjekat;
import domain.Trening;
import java.util.ArrayList;
import java.util.List;

public class SONadjiTreninge extends AbstractSO {

    private List<Trening> treninzi;

    @Override
    protected void executeOperation(Object object) throws Exception {
        SportskiObjekat sportskiObjekat = (SportskiObjekat) object;
        treninzi = new ArrayList<>();

        String uslov = "WHERE id IN (SELECT DISTINCT trening_id FROM termin WHERE objekat_id=" + sportskiObjekat.getId() + ")";
        List<AbstractDomainObject> rezultatPretrage = broker.getAll(new Trening(), uslov);
        for (AbstractDomainObject ado : rezultatPretrage) {
            treninzi.add((Trening) ado);
        }
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof SportskiObjekat)) {
            throw new Exception("Sistem ne moze da pronadje treninge.");
        }
        SportskiObjekat sportskiObjekat = (SportskiObjekat) object;
        if (sportskiObjekat.getId() == null) {
            throw new Exception("Sistem ne moze da pronadje treninge za izabrani objekat.");
        }
    }

    public List<Trening> getTreninzi() {
        return treninzi;
    }
}

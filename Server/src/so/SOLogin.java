package so;

import domain.Korisnik;

public class SOLogin extends AbstractSO {

    private Korisnik k;

    @Override
    protected void executeOperation(Object object) throws Exception {
        k = (Korisnik) object;
        String uslov = "WHERE email='" + k.getEmail() + "' AND lozinka_hash='" + k.getPassword() + "'";
        k = (Korisnik) broker.get(k, uslov);
        System.out.println("Login so: " + k);
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof Korisnik)) {
            throw new Exception("Sistem ne moze da pronadje korisnika");
        }
    }

    public Korisnik getKorisnik() {
        return k;
    }
}

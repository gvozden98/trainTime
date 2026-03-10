package so;

import domain.Administrator;

public class SOLoginAdministrator extends AbstractSO {

    private Administrator administrator;

    @Override
    protected void executeOperation(Object object) throws Exception {
        administrator = (Administrator) object;
        String uslov = "WHERE email='" + administrator.getEmail() + "' AND lozinka_hash='" + administrator.getPassword() + "'";
        administrator = (Administrator) broker.get(administrator, uslov);
        System.out.println("Login admin so: " + administrator);
    }

    @Override
    protected void validate(Object object) throws Exception {
        if (object == null || !(object instanceof Administrator)) {
            throw new Exception("Sistem ne moze da pronadje administratora");
        }
    }

    public Administrator getAdministrator() {
        return administrator;
    }
}

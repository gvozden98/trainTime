package domain;

import java.io.Serializable;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class Administrator implements AbstractDomainObject {

    private Long id;
    private SportskiObjekat sportskiObjekat;
    private String email;
    private String password;

    public Administrator() {
    }

    public Administrator(Long id, SportskiObjekat sportskiObjekat, String email, String password) {
        this.id = id;
        this.sportskiObjekat = sportskiObjekat;
        this.email = email;
        this.password = password;
    }

    @Override
    public String vratiNazivTabele() {
        return "administrator";
    }

    @Override
    public List<AbstractDomainObject> vratiListu(ResultSet rs) throws Exception {
        List<AbstractDomainObject> lista = new ArrayList<>();
        while (rs.next()) {
            Long id = rs.getLong("id");
            Long objekatId = rs.getLong("objekat_id");
            SportskiObjekat sportskiObjekat = new SportskiObjekat();
            sportskiObjekat.setId(objekatId);
            String email = rs.getString("email");
            String password = rs.getString("lozinka_hash");
            Administrator admin = new Administrator(id, sportskiObjekat, email, password);
            lista.add(admin);
        }
        return lista;
    }

    @Override
    public String vratiKoloneZaUbacivanje() {
        return "objekat_id,email,lozinka_hash";
    }

    @Override
    public String vratiVrednostiZaUbacivanje() {
        return "'" + sportskiObjekat.getId() + "','" + email + "','" + password + "'";
    }

    @Override
    public String vratiPrimarniKljuc() {
        return "id=" + id;
    }

    @Override
    public AbstractDomainObject vratiObjekatRS(ResultSet rs) throws Exception {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public String vratiVrednostiZaIzmenu() {
        return "objekat_id='" + sportskiObjekat.getId() + "',email='" + email + "',lozinka_hash='" + password + "'";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SportskiObjekat getSportskiObjekat() {
        return sportskiObjekat;
    }

    public void setSportskiObjekat(SportskiObjekat sportskiObjekat) {
        this.sportskiObjekat = sportskiObjekat;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

package domain;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class Korisnik implements AbstractDomainObject {

    private Long id;
    private String ime;
    private String prezime;
    private String email;
    private Double ocena;
    private String password;

    public Korisnik() {
    }

    public Korisnik(Long id, String ime, String prezime, String email, Double ocena) {
        this(id, ime, prezime, email, ocena, null);
    }

    public Korisnik(Long id, String ime, String prezime, String email, Double ocena, String password) {
        this.id = id;
        this.ime = ime;
        this.prezime = prezime;
        this.email = email;
        this.ocena = ocena;
        this.password = password;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Double getOcena() {
        return ocena;
    }

    public void setOcena(Double ocena) {
        this.ocena = ocena;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String vratiNazivTabele() {
        return "korisnik";
    }

    @Override
    public List<AbstractDomainObject> vratiListu(ResultSet rs) throws Exception {
        List<AbstractDomainObject> lista = new ArrayList<>();
        while (rs.next()) {
            Long id = rs.getLong("id");
            String ime = rs.getString("ime");
            String prezime = rs.getString("prezime");
            String email = rs.getString("email");
            String password = rs.getString("lozinka_hash");
            Korisnik korisnik = new Korisnik(id, ime, prezime, email, null, password);
            lista.add(korisnik);
        }
        return lista;
    }

    @Override
    public String vratiKoloneZaUbacivanje() {
        return "ime,prezime,email,lozinka_hash";
    }

    @Override
    public String vratiVrednostiZaUbacivanje() {
        return "'" + ime + "','" + prezime + "','" + email + "','" + password + "'";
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
        return "ime='" + ime + "',prezime='" + prezime + "',email='" + email + "',lozinka_hash='" + password + "'";
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("id=").append(id);
        sb.append(", ime=").append(ime);
        sb.append(", prezime=").append(prezime);
        sb.append(", email=").append(email);
        sb.append(", ocena=").append(ocena);
        return sb.toString();
    }

}

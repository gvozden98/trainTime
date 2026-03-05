package domain;

import java.io.Serializable;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SportskiObjekat implements AbstractDomainObject {

    private Long id;
    private String naziv;
    private String adresa;
    private String opis;
    private Ocena ocena;

    public SportskiObjekat() {
    }

    public SportskiObjekat(Long id, String naziv, String adresa, String opis, Ocena ocena) {
        this.id = id;
        this.naziv = naziv;
        this.adresa = adresa;
        this.opis = opis;
        this.ocena = ocena;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public String getAdresa() {
        return adresa;
    }

    public void setAdresa(String adresa) {
        this.adresa = adresa;
    }

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

    public Ocena getOcena() {
        return ocena;
    }

    public void setOcena(Ocena ocena) {
        this.ocena = ocena;
    }

    @Override
    public String vratiNazivTabele() {
        return "sportski_objekat";
    }

    @Override
    public List<AbstractDomainObject> vratiListu(ResultSet rs) throws Exception {
        List<AbstractDomainObject> lista = new ArrayList<>();
        while (rs.next()) {
            Long id = rs.getLong("id");
            String naziv = rs.getString("naziv");
            String adresa = rs.getString("adresa");
            String opis = rs.getString("opis");
            SportskiObjekat sportskiObjekat = new SportskiObjekat(id, naziv, adresa, opis, null);
            lista.add(sportskiObjekat);
        }
        return lista;
    }

    @Override
    public String vratiKoloneZaUbacivanje() {
        return "naziv,adresa,opis";
    }

    @Override
    public String vratiVrednostiZaUbacivanje() {
        return "'" + naziv + "','" + adresa + "','" + opis + "'";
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
        return "naziv='" + naziv + "',adresa='" + adresa + "',opis='" + opis + "'";
    }

    @Override
    public String toString() {
        return naziv;
    }

}

package domain;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class Trening implements AbstractDomainObject {

    private Long id;
    private String naziv;
    private String opis;
    private int trajanjeMin;

    public Trening() {
    }

    public Trening(Long id, String naziv, String opis, int trajanjeMin) {
        this.id = id;
        this.naziv = naziv;
        this.opis = opis;
        this.trajanjeMin = trajanjeMin;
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

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

    public int getTrajanjeMin() {
        return trajanjeMin;
    }

    public void setTrajanjeMin(int trajanjeMin) {
        this.trajanjeMin = trajanjeMin;
    }

    @Override
    public String vratiNazivTabele() {
        return "trening";
    }

    @Override
    public List<AbstractDomainObject> vratiListu(ResultSet rs) throws Exception {
        List<AbstractDomainObject> lista = new ArrayList<>();
        while (rs.next()) {
            Long id = rs.getLong("id");
            String naziv = rs.getString("naziv");
            String opis = rs.getString("opis");
            int trajanjeMin = rs.getInt("trajanje_min");
            Trening trening = new Trening(id, naziv, opis, trajanjeMin);
            lista.add(trening);
        }
        return lista;
    }

    @Override
    public String vratiKoloneZaUbacivanje() {
        return "naziv,opis,trajanje_min";
    }

    @Override
    public String vratiVrednostiZaUbacivanje() {
        return "'" + naziv + "','" + opis + "','" + trajanjeMin + "'";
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
        return "naziv='" + naziv + "',opis='" + opis + "',trajanje_min='" + trajanjeMin + "'";
    }

    @Override
    public String toString() {
        return naziv;
    }
}

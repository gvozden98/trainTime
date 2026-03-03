package domain;

import enums.NacinPlacanja;
import java.io.Serializable;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class StavkaRacuna implements AbstractDomainObject {

    private Long id;
    private Racun racun;
    private int rb;
    private String opis;
    private Double iznos;
    private NacinPlacanja nacinPlacanja;
    private Double popust;

    public StavkaRacuna() {
    }

    public StavkaRacuna(Long id, Racun racun, int rb, String opis, Double iznos, NacinPlacanja nacinPlacanja, Double popust) {
        this.id = id;
        this.racun = racun;
        this.rb = rb;
        this.opis = opis;
        this.iznos = iznos;
        this.nacinPlacanja = nacinPlacanja;
        this.popust = popust;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Racun getRacun() {
        return racun;
    }

    public void setRacun(Racun racun) {
        this.racun = racun;
    }

    public int getRb() {
        return rb;
    }

    public void setRb(int rb) {
        this.rb = rb;
    }

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

    public Double getIznos() {
        return iznos;
    }

    public void setIznos(Double iznos) {
        this.iznos = iznos;
    }

    public NacinPlacanja getNacinPlacanja() {
        return nacinPlacanja;
    }

    public void setNacinPlacanja(NacinPlacanja nacinPlacanja) {
        this.nacinPlacanja = nacinPlacanja;
    }

    public Double getPopust() {
        return popust;
    }

    public void setPopust(Double popust) {
        this.popust = popust;
    }

    @Override
    public String vratiNazivTabele() {
        return "stavka_racuna";
    }

    @Override
    public List<AbstractDomainObject> vratiListu(ResultSet rs) throws Exception {
        List<AbstractDomainObject> lista = new ArrayList<>();
        while (rs.next()) {
            Long id = rs.getLong("id");

            Long racunId = rs.getLong("racun_id");
            Racun racun = new Racun();
            racun.setId(racunId);

            int rb = rs.getInt("rb");
            String opis = rs.getString("opis");
            Double iznos = rs.getDouble("iznos");

            String nacinPlacanjaTekst = rs.getString("nacin_placanja");
            NacinPlacanja nacinPlacanja = nacinPlacanjaTekst != null ? NacinPlacanja.valueOf(nacinPlacanjaTekst) : null;

            Double popust = rs.getDouble("popust");

            StavkaRacuna stavkaRacuna = new StavkaRacuna(id, racun, rb, opis, iznos, nacinPlacanja, popust);
            lista.add(stavkaRacuna);
        }
        return lista;
    }

    @Override
    public String vratiKoloneZaUbacivanje() {
        return "racun_id,rb,opis,iznos,nacin_placanja,popust";
    }

    @Override
    public String vratiVrednostiZaUbacivanje() {
        return "'" + racun.getId() + "','" + rb + "','" + opis + "','" + iznos + "','" + nacinPlacanja + "','" + popust + "'";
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
        return "racun_id='" + racun.getId() + "',rb='" + rb + "',opis='" + opis + "',iznos='" + iznos + "',nacin_placanja='" + nacinPlacanja + "',popust='" + popust + "'";
    }
}

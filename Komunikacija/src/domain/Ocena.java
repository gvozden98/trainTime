package domain;

import enums.TipOcene;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Ocena implements AbstractDomainObject {

    private Long id;
    private Rezervacija rezervacija;
    private TipOcene tipOcene;
    private SportskiObjekat sportskiObjekat;
    private Korisnik korisnik;
    private Double vrednost;
    private String komentar;
    private LocalDateTime vremeKreiranja;

    public Ocena() {
    }

    public Ocena(Long id) {
        this.id = id;
    }

    public Ocena(Long id, Rezervacija rezervacija, TipOcene tipOcene, SportskiObjekat sportskiObjekat, Korisnik korisnik, Double vrednost, String komentar, LocalDateTime vremeKreiranja) {
        this.id = id;
        this.rezervacija = rezervacija;
        this.tipOcene = tipOcene;
        this.sportskiObjekat = sportskiObjekat;
        this.korisnik = korisnik;
        this.vrednost = vrednost;
        this.komentar = komentar;
        this.vremeKreiranja = vremeKreiranja;
    }

    @Override
    public String vratiNazivTabele() {
        return "ocena";
    }

    @Override
    public List<AbstractDomainObject> vratiListu(ResultSet rs) throws Exception {
        List<AbstractDomainObject> lista = new ArrayList<>();
        while (rs.next()) {
            Long id = rs.getLong("id");

            Long rezervacijaId = rs.getLong("rezervacija_id");
            Rezervacija rezervacija = new Rezervacija();
            rezervacija.setId(rezervacijaId);

            String tipOceneTekst = rs.getString("tip");
            TipOcene tipOcene = tipOceneTekst != null ? TipOcene.valueOf(tipOceneTekst) : null;

            Long sportskiObjekatId = rs.getLong("objekat_id");
            SportskiObjekat sportskiObjekat = new SportskiObjekat();
            sportskiObjekat.setId(sportskiObjekatId);

            Long korisnikId = rs.getLong("korisnik_id");
            Korisnik korisnik = new Korisnik();
            korisnik.setId(korisnikId);

            Double vrednost = rs.getDouble("vrednost");
            String komentar = rs.getString("komentar");

            Timestamp kreiranoTimestamp = rs.getTimestamp("kreirano_u");
            LocalDateTime vremeKreiranja = kreiranoTimestamp != null ? kreiranoTimestamp.toLocalDateTime() : null;

            Ocena ocena = new Ocena(id, rezervacija, tipOcene, sportskiObjekat, korisnik, vrednost, komentar, vremeKreiranja);
            lista.add(ocena);
        }
        return lista;
    }

    @Override
    public String vratiKoloneZaUbacivanje() {
        return "rezervacija_id,tip,objekat_id,korisnik_id,vrednost,komentar,kreirano_u";
    }

    @Override
    public String vratiVrednostiZaUbacivanje() {
        String komentarSql = komentar != null ? escapeSql(komentar) : "";
        return "'" + rezervacija.getId() + "','" + tipOcene + "','" + sportskiObjekat.getId() + "','" + korisnik.getId() + "','" + vrednost + "','" + komentarSql + "','" + vremeKreiranja + "'";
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
        String komentarSql = komentar != null ? escapeSql(komentar) : "";
        return "rezervacija_id='" + rezervacija.getId() + "',tip='" + tipOcene + "',objekat_id='" + sportskiObjekat.getId() + "',korisnik_id='" + korisnik.getId() + "',vrednost='" + vrednost + "',komentar='" + komentarSql + "',kreirano_u='" + vremeKreiranja + "'";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Rezervacija getRezervacija() {
        return rezervacija;
    }

    public void setRezervacija(Rezervacija rezervacija) {
        this.rezervacija = rezervacija;
    }

    public TipOcene getTipOcene() {
        return tipOcene;
    }

    public void setTipOcene(TipOcene tipOcene) {
        this.tipOcene = tipOcene;
    }

    public SportskiObjekat getSportskiObjekat() {
        return sportskiObjekat;
    }

    public void setSportskiObjekat(SportskiObjekat sportskiObjekat) {
        this.sportskiObjekat = sportskiObjekat;
    }

    public Korisnik getKorisnik() {
        return korisnik;
    }

    public void setKorisnik(Korisnik korisnik) {
        this.korisnik = korisnik;
    }

    public Double getVrednost() {
        return vrednost;
    }

    public void setVrednost(Double vrednost) {
        this.vrednost = vrednost;
    }

    public String getKomentar() {
        return komentar;
    }

    public void setKomentar(String komentar) {
        this.komentar = komentar;
    }

    public LocalDateTime getVremeKreiranja() {
        return vremeKreiranja;
    }

    public void setVremeKreiranja(LocalDateTime vremeKreiranja) {
        this.vremeKreiranja = vremeKreiranja;
    }
    
    private String escapeSql(String vrednost) {
        return vrednost.replace("'", "''");
    }
}

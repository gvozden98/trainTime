package domain;

import enums.StatusRacuna;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Racun implements AbstractDomainObject {

    private Long id;
    private Rezervacija rezervacija;
    private String brojRacuna;
    private Double ukupanIznos;
    private StatusRacuna statusRacuna;
    private LocalDateTime vremeKreiranja;

    public Racun() {
    }

    public Racun(Long id, Rezervacija rezervacija, String brojRacuna, Double ukupanIznos, StatusRacuna statusRacuna, LocalDateTime vremeKreiranja) {
        this.id = id;
        this.rezervacija = rezervacija;
        this.brojRacuna = brojRacuna;
        this.ukupanIznos = ukupanIznos;
        this.statusRacuna = statusRacuna;
        this.vremeKreiranja = vremeKreiranja;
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

    public String getBrojRacuna() {
        return brojRacuna;
    }

    public void setBrojRacuna(String brojRacuna) {
        this.brojRacuna = brojRacuna;
    }

    public Double getUkupanIznos() {
        return ukupanIznos;
    }

    public void setUkupanIznos(Double ukupanIznos) {
        this.ukupanIznos = ukupanIznos;
    }

    public StatusRacuna getStatusRacuna() {
        return statusRacuna;
    }

    public void setStatusRacuna(StatusRacuna statusRacuna) {
        this.statusRacuna = statusRacuna;
    }

    public LocalDateTime getVremeKreiranja() {
        return vremeKreiranja;
    }

    public void setVremeKreiranja(LocalDateTime vremeKreiranja) {
        this.vremeKreiranja = vremeKreiranja;
    }

    @Override
    public String vratiNazivTabele() {
        return "racun";
    }

    @Override
    public List<AbstractDomainObject> vratiListu(ResultSet rs) throws Exception {
        List<AbstractDomainObject> lista = new ArrayList<>();
        while (rs.next()) {
            Long id = rs.getLong("id");

            Long rezervacijaId = rs.getLong("rezervacija_id");
            Rezervacija rezervacija = new Rezervacija();
            rezervacija.setId(rezervacijaId);

            String brojRacuna = rs.getString("broj_racuna");
            Double ukupanIznos = rs.getDouble("ukupan_iznos");

            String status = rs.getString("status");
            StatusRacuna statusRacuna = status != null ? StatusRacuna.valueOf(status) : null;

            Timestamp kreiranoTimestamp = rs.getTimestamp("vreme_kreiranja");
            LocalDateTime vremeKreiranja = kreiranoTimestamp != null ? kreiranoTimestamp.toLocalDateTime() : null;

            Racun racun = new Racun(id, rezervacija, brojRacuna, ukupanIznos, statusRacuna, vremeKreiranja);
            lista.add(racun);
        }
        return lista;
    }

    @Override
    public String vratiKoloneZaUbacivanje() {
        return "rezervacija_id,broj_racuna,ukupan_iznos,status,vreme_kreiranja";
    }

    @Override
    public String vratiVrednostiZaUbacivanje() {
        return "'" + rezervacija.getId() + "','" + brojRacuna + "','" + ukupanIznos + "','" + statusRacuna + "','" + vremeKreiranja + "'";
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
        return "rezervacija_id='" + rezervacija.getId() + "',broj_racuna='" + brojRacuna + "',ukupan_iznos='" + ukupanIznos + "',status='" + statusRacuna + "',vreme_kreiranja='" + vremeKreiranja + "'";
    }
}

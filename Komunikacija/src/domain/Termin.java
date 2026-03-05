package domain;

import enums.StatusTermina;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Termin implements AbstractDomainObject {

    private Long id;
    private SportskiObjekat sportskiObjekat;
    private Trening trening;
    private LocalDateTime pocetak;
    private LocalDateTime kraj;
    private int kapacitet;
    private Double cena;
    private StatusTermina statusTermina;

    public Termin() {
    }

    public Termin(Long id, SportskiObjekat sportskiObjekat, Trening trening, LocalDateTime pocetak, LocalDateTime kraj, int kapacitet, Double cena, StatusTermina statusTermina) {
        this.id = id;
        this.sportskiObjekat = sportskiObjekat;
        this.trening = trening;
        this.pocetak = pocetak;
        this.kraj = kraj;
        this.kapacitet = kapacitet;
        this.cena = cena;
        this.statusTermina = statusTermina;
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

    public Trening getTrening() {
        return trening;
    }

    public void setTrening(Trening trening) {
        this.trening = trening;
    }

    public LocalDateTime getPocetak() {
        return pocetak;
    }

    public void setPocetak(LocalDateTime pocetak) {
        this.pocetak = pocetak;
    }

    public LocalDateTime getKraj() {
        return kraj;
    }

    public void setKraj(LocalDateTime kraj) {
        this.kraj = kraj;
    }

    public int getKapacitet() {
        return kapacitet;
    }

    public void setKapacitet(int kapacitet) {
        this.kapacitet = kapacitet;
    }

    public Double getCena() {
        return cena;
    }

    public void setCena(Double cena) {
        this.cena = cena;
    }

    public StatusTermina getStatusTermina() {
        return statusTermina;
    }

    public void setStatusTermina(StatusTermina statusTermina) {
        this.statusTermina = statusTermina;
    }

    @Override
    public String vratiNazivTabele() {
        return "termin";
    }

    @Override
    public List<AbstractDomainObject> vratiListu(ResultSet rs) throws Exception {
        List<AbstractDomainObject> lista = new ArrayList<>();
        while (rs.next()) {
            Long id = rs.getLong("id");
            Long sportskiObjekatId = rs.getLong("objekat_id");
            SportskiObjekat sportskiObjekat = new SportskiObjekat();
            sportskiObjekat.setId(sportskiObjekatId);

            Long treningId = rs.getLong("trening_id");
            Trening trening = new Trening();
            trening.setId(treningId);

            Timestamp pocetakTimestamp = rs.getTimestamp("pocetak");
            LocalDateTime pocetak = pocetakTimestamp != null ? pocetakTimestamp.toLocalDateTime() : null;

            Timestamp krajTimestamp = rs.getTimestamp("kraj");
            LocalDateTime kraj = krajTimestamp != null ? krajTimestamp.toLocalDateTime() : null;

            int kapacitet = rs.getInt("kapacitet");
            Double cena = rs.getDouble("cena");
            String status = rs.getString("status_termina");
            StatusTermina statusTermina = mapirajStatus(status);

            Termin termin = new Termin(id, sportskiObjekat, trening, pocetak, kraj, kapacitet, cena, statusTermina);
            lista.add(termin);
        }
        return lista;
    }

    @Override
    public String vratiKoloneZaUbacivanje() {
        return "sportski_objekat_id,trening_id,pocetak,kraj,kapacitet,cena,status_termina";
    }

    @Override
    public String vratiVrednostiZaUbacivanje() {
        return "'" + sportskiObjekat.getId() + "','" + trening.getId() + "','" + pocetak + "','" + kraj + "','" + kapacitet + "','" + cena + "','" + statusTermina + "'";
    }

    @Override
    public String vratiPrimarniKljuc() {
        return "id=" + id;
    }

    @Override
    public AbstractDomainObject vratiObjekatRS(ResultSet rs) throws Exception {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String vratiVrednostiZaIzmenu() {
        return "sportski_objekat_id='" + sportskiObjekat.getId() + "',trening_id='" + trening.getId() + "',pocetak='" + pocetak + "',kraj='" + kraj + "',kapacitet='" + kapacitet + "',cena='" + cena + "',status_termina='" + statusTermina + "'";
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        DateTimeFormatter formatterMM = DateTimeFormatter.ofPattern("HH:mm");
        String pocetakTekst = pocetak != null ? pocetak.format(formatter) : "-";
        String krajTekst = kraj != null ? kraj.format(formatterMM) : "-";
        return pocetakTekst + "  - " + krajTekst;
    }

    private StatusTermina mapirajStatus(String status) {
        if (status == null) {
            return null;
        }

        String normalizovan = status.trim().toUpperCase();
        if ("ACTIVE".equals(normalizovan)) {
            return StatusTermina.AKTIVAN;
        }
        if ("INACTIVE".equals(normalizovan)) {
            return StatusTermina.NEAKTIVAN;
        }
        return StatusTermina.valueOf(normalizovan);
    }
}

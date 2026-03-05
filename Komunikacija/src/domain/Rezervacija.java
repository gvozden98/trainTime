package domain;

import enums.StatusRezervacije;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Rezervacija implements AbstractDomainObject {

    private Long id;
    private Termin termin;
    private Korisnik korisnik;
    private StatusRezervacije statusRezervacije;
    private LocalDateTime kreiranoU;
    private Administrator administrator;
    private String razlogOdbijanja;

    public Rezervacija() {
    }

    public Rezervacija(Long id, Termin termin, Korisnik korisnik, StatusRezervacije statusRezervacije, LocalDateTime kreiranoU, Administrator administrator, String razlogOdbijanja) {
        this.id = id;
        this.termin = termin;
        this.korisnik = korisnik;
        this.statusRezervacije = statusRezervacije;
        this.kreiranoU = kreiranoU;
        this.administrator = administrator;
        this.razlogOdbijanja = razlogOdbijanja;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Termin getTermin() {
        return termin;
    }

    public void setTermin(Termin termin) {
        this.termin = termin;
    }

    public Korisnik getKorisnik() {
        return korisnik;
    }

    public void setKorisnik(Korisnik korisnik) {
        this.korisnik = korisnik;
    }

    public StatusRezervacije getStatusRezervacije() {
        return statusRezervacije;
    }

    public void setStatusRezervacije(StatusRezervacije statusRezervacije) {
        this.statusRezervacije = statusRezervacije;
    }

    public LocalDateTime getKreiranoU() {
        return kreiranoU;
    }

    public void setKreiranoU(LocalDateTime kreiranoU) {
        this.kreiranoU = kreiranoU;
    }

    public Administrator getAdministrator() {
        return administrator;
    }

    public void setAdministrator(Administrator administrator) {
        this.administrator = administrator;
    }

    public String getRazlogOdbijanja() {
        return razlogOdbijanja;
    }

    public void setRazlogOdbijanja(String razlogOdbijanja) {
        this.razlogOdbijanja = razlogOdbijanja;
    }

    @Override
    public String vratiNazivTabele() {
        return "rezervacija";
    }

    @Override
    public List<AbstractDomainObject> vratiListu(ResultSet rs) throws Exception {
        List<AbstractDomainObject> lista = new ArrayList<>();
        while (rs.next()) {
            Long id = rs.getLong("id");

            Long terminId = rs.getLong("termin_id");
            Termin termin = new Termin();
            termin.setId(terminId);

            Long korisnikId = rs.getLong("korisnik_id");
            Korisnik korisnik = new Korisnik();
            korisnik.setId(korisnikId);

            String status = rs.getString("status");
            StatusRezervacije statusRezervacije = status != null ? StatusRezervacije.valueOf(status) : null;

            Timestamp kreiranoTimestamp = rs.getTimestamp("kreirano_u");
            LocalDateTime kreiranoU = kreiranoTimestamp != null ? kreiranoTimestamp.toLocalDateTime() : null;

            Long administratorId = rs.getLong("potvrdio_admin_id");
            Administrator administrator = null;
            if (!rs.wasNull()) {
                administrator = new Administrator();
                administrator.setId(administratorId);
            }

            String razlogOdbijanja = rs.getString("razlog_odbijanja");

            Rezervacija rezervacija = new Rezervacija(id, termin, korisnik, statusRezervacije, kreiranoU, administrator, razlogOdbijanja);
            lista.add(rezervacija);
        }
        return lista;
    }

    @Override
    public String vratiKoloneZaUbacivanje() {
        return "termin_id,korisnik_id,status,kreirano_u,potvrdio_admin_id,razlog_odbijanja";
    }

    @Override
    public String vratiVrednostiZaUbacivanje() {
        String adminIdSql = administrator != null && administrator.getId() != null ? "'" + administrator.getId() + "'" : "NULL";
        String razlogSql = razlogOdbijanja != null ? "'" + razlogOdbijanja + "'" : "NULL";
        return "'" + termin.getId() + "','" + korisnik.getId() + "','" + statusRezervacije + "','" + kreiranoU + "'," + adminIdSql + "," + razlogSql;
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
        String adminIdSql = administrator != null && administrator.getId() != null ? "'" + administrator.getId() + "'" : "NULL";
        String razlogSql = razlogOdbijanja != null ? "'" + razlogOdbijanja + "'" : "NULL";
        return "termin_id='" + termin.getId() + "',korisnik_id='" + korisnik.getId() + "',status='" + statusRezervacije + "',kreirano_u='" + kreiranoU + "',potvrdio_admin_id=" + adminIdSql + ",razlog_odbijanja=" + razlogSql;
    }
}

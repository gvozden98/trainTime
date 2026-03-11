/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import domain.Administrator;
import domain.Korisnik;
import domain.Ocena;
import domain.Rezervacija;
import domain.SportskiObjekat;
import domain.Termin;
import domain.Trening;
import java.util.List;
import komunikacija.KreirajRezervacijuRequest;
import komunikacija.KreirajRezervacijuResponse;
import komunikacija.IzmeniRezervacijuRequest;
import so.SOIzmeniRezervaciju;
import so.SOLogin;
import so.SOLoginAdministrator;
import so.SONadjiRezervacijeNaCekanjuZaObjekat;
import so.SOKreirajRacun;
import so.SONadjiRezervacijeZaKorisnika;
import so.SONadjiSportskeObj;
import so.SONadjiTermine;
import so.SONadjiTreninge;
import so.SOOdbijRezervaciju;
import so.SOOdobriRezervaciju;
import so.SOOznaciZavrseneRezervacije;
import so.SOOtkaziRezervaciju;
import so.SOSacuvajOcenu;

/**
 *
 * @author Ognjen
 */
public class ServerController {

    private static ServerController instance;

    private ServerController() {
    }

    public static ServerController getInstance() {
        if (instance == null) {
            instance = new ServerController();
        }

        return instance;
    }

    public Korisnik login(Korisnik k) throws Exception {
        SOLogin so = new SOLogin();
        so.execute((Korisnik) k);
        return so.getKorisnik();
    }

    public Administrator loginAdministrator(Administrator administrator) throws Exception {
        SOLoginAdministrator so = new SOLoginAdministrator();
        so.execute(administrator);
        return so.getAdministrator();
    }

    public List<SportskiObjekat> nadjiSportskeObjekte(SportskiObjekat kriterijum) throws Exception {
        SONadjiSportskeObj so = new SONadjiSportskeObj();
        so.execute(kriterijum);
        return so.getSportskiObjekti();
    }

    public List<Trening> nadjiTreningeZaObjekat(SportskiObjekat sportskiObjekat) throws Exception {
        SONadjiTreninge so = new SONadjiTreninge();
        so.execute(sportskiObjekat);
        return so.getTreninzi();
    }

    public List<Termin> nadjiTermineZaObjekatITrening(Termin kriterijum) throws Exception {
        SONadjiTermine so = new SONadjiTermine();
        so.execute(kriterijum);
        return so.getTermini();
    }

    public KreirajRezervacijuResponse kreirajRezervaciju(KreirajRezervacijuRequest request) throws Exception {
        SOKreirajRacun so = new SOKreirajRacun();
        so.execute(request);
        return so.getResponse();
    }

    public List<Rezervacija> nadjiRezervacijeZaKorisnika(Korisnik korisnik) throws Exception {
        SOOznaciZavrseneRezervacije soOznaciZavrsene = new SOOznaciZavrseneRezervacije();
        soOznaciZavrsene.execute(korisnik);

        SONadjiRezervacijeZaKorisnika so = new SONadjiRezervacijeZaKorisnika();
        so.execute(korisnik);
        return so.getRezervacije();
    }

    public List<Rezervacija> nadjiRezervacijeNaCekanjuZaObjekat(Administrator administrator) throws Exception {
        SONadjiRezervacijeNaCekanjuZaObjekat so = new SONadjiRezervacijeNaCekanjuZaObjekat();
        so.execute(administrator);
        return so.getRezervacije();
    }

    public void odobriRezervaciju(Rezervacija rezervacija, Administrator administrator) throws Exception {
        rezervacija.setAdministrator(administrator);
        SOOdobriRezervaciju so = new SOOdobriRezervaciju();
        so.execute(rezervacija);
    }

    public void odbijRezervaciju(Rezervacija rezervacija, Administrator administrator, String komentar) throws Exception {
        rezervacija.setAdministrator(administrator);
        rezervacija.setRazlogOdbijanja(komentar);
        SOOdbijRezervaciju so = new SOOdbijRezervaciju();
        so.execute(rezervacija);
    }

    public void otkaziRezervaciju(Rezervacija rezervacija) throws Exception {
        SOOtkaziRezervaciju so = new SOOtkaziRezervaciju();
        so.execute(rezervacija);
    }

    public void izmeniRezervaciju(IzmeniRezervacijuRequest request) throws Exception {
        SOIzmeniRezervaciju so = new SOIzmeniRezervaciju();
        so.execute(request);
    }

    public void sacuvajOcenu(Ocena ocena) throws Exception {
        SOSacuvajOcenu so = new SOSacuvajOcenu();
        so.execute(ocena);
    }
}

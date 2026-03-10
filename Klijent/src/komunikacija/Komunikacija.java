/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package komunikacija;

import domain.Korisnik;
import domain.Ocena;
import domain.Rezervacija;
import domain.SportskiObjekat;
import domain.Termin;
import domain.Trening;
import enums.Operation;
import java.net.Socket;
import java.util.List;
import komunikacija.KreirajRezervacijuRequest;
import komunikacija.KreirajRezervacijuResponse;
import komunikacija.IzmeniRezervacijuRequest;

/**
 *
 * @author Ognjen
 */
public class Komunikacija {

    private static Komunikacija instance;

    private Socket socket;
    private Sender sender;
    private Receiver receiver;

    private Komunikacija() {

    }

    public static Komunikacija getInstance() {
        if (instance == null) {
            instance = new Komunikacija();
        }
        return instance;
    }

    public void connect() {
        try {
            socket = new Socket("127.0.0.1", 9000);
            sender = new Sender(socket);
            receiver = new Receiver(socket);
        } catch (Exception e) {
            System.out.println("Greska prilikom povezivanja sa serverom!" + e.getMessage());
            e.printStackTrace();
        }
    }

    public void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (Exception ignored) {
        } finally {
            socket = null;
            sender = null;
            receiver = null;
        }
    }

    public Korisnik login(Korisnik k) throws Exception {
        Request request = new Request(Operation.LOGIN, k);
        sender.send(request);
        Response response = (Response) receiver.receive();
        if (response.getException() != null) {
            throw response.getException();
        }
        return (Korisnik) response.getResponse();
    }

    public void logout(Korisnik k) throws Exception {
        Request request = new Request(Operation.LOGOUT, k);
        sender.send(request);
        Response response = (Response) receiver.receive();
        if (response.getException() != null) {
            throw response.getException();
        }
    }

    public List<SportskiObjekat> getAllSportskiObjekti() throws Exception {
        Request request = new Request(Operation.GET_ALL_SPORTSKI_OBJEKTI, new SportskiObjekat());
        sender.send(request);
        Response response = (Response) receiver.receive();
        if (response.getException() != null) {
            throw response.getException();
        }
        return (List<SportskiObjekat>) response.getResponse();
    }

    public List<Trening> getTreninziZaObjekat(SportskiObjekat sportskiObjekat) throws Exception {
        Request request = new Request(Operation.GET_TRENINZI_ZA_OBJEKAT, sportskiObjekat);
        sender.send(request);
        Response response = (Response) receiver.receive();
        if (response.getException() != null) {
            throw response.getException();
        }
        return (List<Trening>) response.getResponse();
    }

    public List<Termin> getTerminiZaObjekatITrening(Termin kriterijum) throws Exception {
        Request request = new Request(Operation.GET_TERMINI_ZA_OBJEKAT_I_TRENING, kriterijum);
        sender.send(request);
        Response response = (Response) receiver.receive();
        if (response.getException() != null) {
            throw response.getException();
        }
        return (List<Termin>) response.getResponse();
    }

    public KreirajRezervacijuResponse kreirajRezervaciju(KreirajRezervacijuRequest requestData) throws Exception {
        Request request = new Request(Operation.KREIRAJ_REZERVACIJU, requestData);
        sender.send(request);
        Response response = (Response) receiver.receive();
        if (response.getException() != null) {
            throw response.getException();
        }
        return (KreirajRezervacijuResponse) response.getResponse();
    }

    public List<Rezervacija> getRezervacijeZaKorisnika(Korisnik korisnik) throws Exception {
        Request request = new Request(Operation.GET_REZERVACIJE_ZA_KORISNIKA, korisnik);
        sender.send(request);
        Response response = (Response) receiver.receive();
        if (response.getException() != null) {
            throw response.getException();
        }
        return (List<Rezervacija>) response.getResponse();
    }

    public void otkaziRezervaciju(Rezervacija rezervacija) throws Exception {
        Request request = new Request(Operation.OTKAZI_REZERVACIJU, rezervacija);
        sender.send(request);
        Response response = (Response) receiver.receive();
        if (response.getException() != null) {
            throw response.getException();
        }
    }

    public void izmeniRezervaciju(IzmeniRezervacijuRequest requestData) throws Exception {
        Request request = new Request(Operation.IZMENI_REZERVACIJU, requestData);
        sender.send(request);
        Response response = (Response) receiver.receive();
        if (response.getException() != null) {
            throw response.getException();
        }
    }

    public void sacuvajOcenu(Ocena ocena) throws Exception {
        Request request = new Request(Operation.SACUVAJ_OCENU, ocena);
        sender.send(request);
        Response response = (Response) receiver.receive();
        if (response.getException() != null) {
            throw response.getException();
        }
    }

}

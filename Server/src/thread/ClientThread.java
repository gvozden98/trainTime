package thread;

import controller.ServerController;
import domain.Korisnik;
import domain.Ocena;
import domain.Rezervacija;
import domain.SportskiObjekat;
import domain.Termin;
import domain.Trening;
import java.io.EOFException;
import java.net.SocketException;
import java.net.Socket;
import java.util.List;
import komunikacija.KreirajRezervacijuRequest;
import komunikacija.KreirajRezervacijuResponse;
import komunikacija.IzmeniRezervacijuRequest;
import komunikacija.Receiver;
import komunikacija.Request;
import komunikacija.Response;
import komunikacija.Sender;
import server.Server;

public class ClientThread extends Thread {

    private Socket socket;
    private Sender sender;
    private Receiver receiver;
    private Server server;
    boolean running = false;
    private String trenutniKorisnik;
    private boolean cleanedUp = false;

    public ClientThread(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        sender = new Sender(socket);
        receiver = new Receiver(socket);
    }

    @Override
    public void run() {
        running = true;
        while (running) {
            try {
                Object raw = receiver.receive();
                if (!(raw instanceof Request)) {
                    running = false;
                    break;
                }
                Request request = (Request) raw;
                Response response = new Response();
                try {
                    switch (request.getOperation()) {
                        case LOGIN:
                            Korisnik k = (Korisnik) request.getArgument();
                            k = ServerController.getInstance().login(k);
                            if (k == null) {
                                throw new Exception("Neispravan email ili lozinka.");
                            }
                            server.handleLogin(this, k.getEmail());
                            response.setResponse(k);
                            break;
                        case LOGOUT:
                            Korisnik kUlogovan = (Korisnik) request.getArgument();
                            response.setResponse(kUlogovan);
                            running = false;
                            break;
                        case GET_ALL_SPORTSKI_OBJEKTI:
                            SportskiObjekat kriterijum = (SportskiObjekat) request.getArgument();
                            List<SportskiObjekat> sportskiObjekti = ServerController.getInstance().nadjiSportskeObjekte(kriterijum);
                            response.setResponse(sportskiObjekti);
                            break;
                        case GET_TRENINZI_ZA_OBJEKAT:
                            SportskiObjekat sportskiObjekat = (SportskiObjekat) request.getArgument();
                            List<Trening> treninzi = ServerController.getInstance().nadjiTreningeZaObjekat(sportskiObjekat);
                            response.setResponse(treninzi);
                            break;
                        case GET_TERMINI_ZA_OBJEKAT_I_TRENING:
                            Termin kriterijumTermina = (Termin) request.getArgument();
                            List<Termin> termini = ServerController.getInstance().nadjiTermineZaObjekatITrening(kriterijumTermina);
                            response.setResponse(termini);
                            break;
                        case KREIRAJ_REZERVACIJU:
                            KreirajRezervacijuRequest rezervacijaRequest = (KreirajRezervacijuRequest) request.getArgument();
                            KreirajRezervacijuResponse rezervacijaResponse = ServerController.getInstance().kreirajRezervaciju(rezervacijaRequest);
                            response.setResponse(rezervacijaResponse);
                            break;
                        case GET_REZERVACIJE_ZA_KORISNIKA:
                            Korisnik korisnik = (Korisnik) request.getArgument();
                            List<Rezervacija> rezervacije = ServerController.getInstance().nadjiRezervacijeZaKorisnika(korisnik);
                            response.setResponse(rezervacije);
                            break;
                        case OTKAZI_REZERVACIJU:
                            Rezervacija rezervacijaZaOtkazivanje = (Rezervacija) request.getArgument();
                            ServerController.getInstance().otkaziRezervaciju(rezervacijaZaOtkazivanje);
                            response.setResponse(null);
                            break;
                        case IZMENI_REZERVACIJU:
                            IzmeniRezervacijuRequest zahtevZaIzmenu = (IzmeniRezervacijuRequest) request.getArgument();
                            ServerController.getInstance().izmeniRezervaciju(zahtevZaIzmenu);
                            response.setResponse(null);
                            break;
                        case SACUVAJ_OCENU:
                            Ocena ocena = (Ocena) request.getArgument();
                            ServerController.getInstance().sacuvajOcenu(ocena);
                            response.setResponse(null);
                            break;
                        default:
                            throw new AssertionError();
                    }

                } catch (Exception e) {
                    response.setException(e);
                }
                sender.send(response);
            } catch (EOFException | SocketException e) {
                // Klijent je zatvorio konekciju: normalan prekid rada niti.
                running = false;
            } catch (Exception e) {
                if (running) {
                    System.out.println("Greska pri izvrsavanju operacija: " + e.getMessage());
                    e.printStackTrace();
                }
                running = false;
            }
        }
        stopRunning();
    }

    public void stopRunning() {
        running = false;
        closeAndCleanup();
        interrupt();
    }

    public String getTrenutniKorisnik() {
        return trenutniKorisnik;
    }

    public void setTrenutniKorisnik(String trenutniKorisnik) {
        this.trenutniKorisnik = trenutniKorisnik;
    }

    private synchronized void closeAndCleanup() {
        if (cleanedUp) {
            return;
        }
        cleanedUp = true;

        try {
            if (!socket.isClosed()) {
                socket.close();
            }
        } catch (Exception ignored) {
        } finally {
            server.removeClient(this);
        }
    }

}

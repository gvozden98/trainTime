package thread;

import controller.ServerController;
import domain.Korisnik;
import java.io.EOFException;
import java.net.SocketException;
import java.net.Socket;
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

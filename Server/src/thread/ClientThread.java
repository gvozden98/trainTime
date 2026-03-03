package thread;

import controller.ServerController;
import domain.Korisnik;
import java.net.Socket;
import komunikacija.Receiver;
import komunikacija.Request;
import komunikacija.Response;
import komunikacija.Sender;

public class ClientThread extends Thread {

    Socket socket;
    Sender sender;
    Receiver receiver;
    boolean running = false;

    public ClientThread(Socket socket) {
        this.socket = socket;
        sender = new Sender(socket);
        receiver = new Receiver(socket);
    }

    @Override
    public void run() {
        running = true;
        while (running) {
            try {
                Request request = (Request) receiver.receive();
                Response response = new Response();
                try {
                    switch (request.getOperation()) {
                        case LOGIN:
                            Korisnik k = (Korisnik) request.getArgument();
                            k = ServerController.getInstance().login(k);
                            response.setResponse(k);
                            break;
                        default:
                            throw new AssertionError();
                    }

                } catch (Exception e) {
                    response.setException(e);
                }
                sender.send(response);
            } catch (Exception e) {
                System.out.println("Greska pri izvrsavanju operacija" + e.getMessage());
            }
        }
    }

    public void stopRunning() {
        running = false;
        try {
            socket.close();
        } catch (Exception ignored) {
        }
        interrupt();
    }

}

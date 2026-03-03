package thread;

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
                switch (request.getOperation()) {
                    case LOGIN:

                        break;
                    default:
                        throw new AssertionError();
                }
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

package komunikacija;

import java.io.ObjectInputStream;
import java.net.Socket;

public class Receiver {

    private final Socket socket;
    private ObjectInputStream in;

    public Receiver(Socket socket) {
        this.socket = socket;
    }

    public synchronized Object receive() throws Exception {
        if (in == null) {
            in = new ObjectInputStream(socket.getInputStream());
        }
        return in.readObject();
    }
}

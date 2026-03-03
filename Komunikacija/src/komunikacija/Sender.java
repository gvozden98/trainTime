package komunikacija;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;

public class Sender implements Serializable {

    private final Socket socket;
    private ObjectOutputStream out;

    public Sender(Socket socket) {
        this.socket = socket;
    }

    public synchronized void send(Object obj) throws IOException {
        if (out == null) {
            out = new ObjectOutputStream(socket.getOutputStream());
        }
        out.writeObject(obj);
        out.flush();
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package komunikacija;

import domain.Korisnik;
import enums.Operation;
import java.net.Socket;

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

}

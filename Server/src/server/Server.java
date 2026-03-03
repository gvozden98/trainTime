/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import thread.ClientThread;

/**
 *
 * @author Ognjen
 */
public class Server extends Thread {

    private volatile boolean running = false;
    private ServerSocket serverSocket;

    private List<ClientThread> klijenti = new CopyOnWriteArrayList<>();
    private List<ClientThread> onlineKlijenti = new CopyOnWriteArrayList<>();

    public Server() {
    }

    @Override
    public void run() {
        running = true;
        try {
            serverSocket = new ServerSocket(9000);
            System.out.println("Server je pokrenut");
            while (running) {
                Socket socket = serverSocket.accept();
                System.out.println("Klijent je povezan");

                ClientThread clientThread = new ClientThread(socket, this);

                klijenti.add(clientThread);
                clientThread.start();
            }
        } catch (Exception e) {
            if (running) {
                System.out.println(e.getMessage());
                e.printStackTrace();
            }
        } finally {
            stopServer();
        }
    }

    public void stopServer() {
        running = false;

        for (ClientThread clientThread : klijenti) {
            clientThread.stopRunning();
        }

        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (Exception ignored) {
            }
        }
    }

    public synchronized void handleLogin(ClientThread ct, String korisnik) throws Exception {
        for (ClientThread clientThread : onlineKlijenti) {
            String trenutnoUlogovan = clientThread.getTrenutniKorisnik();
            if (clientThread != ct && trenutnoUlogovan != null && trenutnoUlogovan.equals(korisnik)) {
                throw new Exception("Korisnik je vec ulogovan!");
            }
        }

        if (!onlineKlijenti.contains(ct)) {
            onlineKlijenti.add(ct);
        }
        ct.setTrenutniKorisnik(korisnik);
    }

    public void removeClient(ClientThread clientThread) {
        klijenti.remove(clientThread);
        onlineKlijenti.remove(clientThread);
        if (clientThread.getTrenutniKorisnik() != null) {
            System.out.println("Klijent odjavljen: " + clientThread.getTrenutniKorisnik());
        }
    }

}

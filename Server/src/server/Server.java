/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import thread.ClientThread;

/**
 *
 * @author Ognjen
 */
public class Server extends Thread {

    boolean kraj = false;
    ServerSocket serverSoket;

    List<ClientThread> klijenti;

    public Server() {

        klijenti = new ArrayList<>();
    }

    @Override
    public void run() {

        try {
            serverSoket = new ServerSocket(9000);
            System.out.println("Server je pokrenut");
            while (!kraj) {
                Socket socket = serverSoket.accept();
                System.out.println("Klijent je povezan");

                ClientThread clientThread = new ClientThread(socket);

                klijenti.add(clientThread);
                clientThread.start();
            }
        } catch (IOException ex) {
            System.out.println("Greska pri pokretanju servera!");
        }
    }

    public void zaustaviServer() {
        kraj = true;
        try {

            for (ClientThread clientThread : klijenti) {
                clientThread.stopRunning();
            }
            serverSoket.close();
        } catch (IOException ex) {
            System.out.println("Greska pri pri zaustavljanju" + ex.getMessage());
            ex.printStackTrace();
        }
    }

}

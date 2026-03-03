/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import domain.Korisnik;
import so.SOLogin;

/**
 *
 * @author Ognjen
 */
public class ServerController {

    private static ServerController instance;

    private ServerController() {
    }

    public static ServerController getInstance() {
        if (instance == null) {
            instance = new ServerController();
        }

        return instance;
    }

    public Korisnik login(Korisnik k) throws Exception {
        SOLogin so = new SOLogin();
        so.execute((Korisnik) k);
        return so.getKorisnik();
    }
}

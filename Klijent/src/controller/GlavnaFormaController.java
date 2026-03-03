/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import cordinator.MainCordinator;
import domain.Korisnik;
import forme.GlavnaForma;

/**
 *
 * @author Ognjen
 */
public class GlavnaFormaController {

    private final GlavnaForma glavnaForma;

    public GlavnaFormaController(GlavnaForma glavnaForma) {
        this.glavnaForma = glavnaForma;
        addActionListners();
    }

    public void otvoriGlavnuFormu() {
        Korisnik ulogovan = MainCordinator.getInstance().getUlogovan();
        glavnaForma.setResizable(false);
        glavnaForma.setTitle("TrainTime");

    }

    private void addActionListners() {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void otvori() {
        if (glavnaForma != null) {
            glavnaForma.setVisible(true);
        }
    }

}

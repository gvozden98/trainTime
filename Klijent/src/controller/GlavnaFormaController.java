/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import cordinator.MainCordinator;
import domain.Korisnik;
import forme.GlavnaForma;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
        glavnaForma.getImejLabel().setText(ulogovan.getIme());
        glavnaForma.setVisible(true);

    }

    private void addActionListners() {
        glavnaForma.idiNaRezervacijuActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                glavnaForma.getjTabbedPane1().setSelectedIndex(2);
            }
        });
    }

}

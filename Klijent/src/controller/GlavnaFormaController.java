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
import javax.swing.JOptionPane;
import komunikacija.Komunikacija;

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

        glavnaForma.logoutAddActionListner(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }

            public void logout() {
                try {
                    Komunikacija.getInstance().logout(MainCordinator.getInstance().getUlogovan());
                    Komunikacija.getInstance().disconnect();
                    MainCordinator.getInstance().setUlogovan(null);
                    JOptionPane.showMessageDialog(glavnaForma, "Uspesno ste se izlogovali", "Dovidjenja", JOptionPane.INFORMATION_MESSAGE);
                    glavnaForma.setVisible(false);
                    glavnaForma.dispose();
                    System.exit(0);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(glavnaForma, e.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
                }
            }

        });

        glavnaForma.izaberiSportskiObjekatAddActionListner(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MainCordinator.getInstance().otvoriIzaberiSportskiObjekatDialog();
            }
        });

        glavnaForma.izaberiTreningAddActionListner(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MainCordinator.getInstance().otvoriIzaberiTreningDialog();
            }
        });

        glavnaForma.izaberiTerminAddActionListner(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MainCordinator.getInstance().otvoriIzaberiTerminDialog();
            }
        });

        glavnaForma.rezervisiAddActionListner(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MainCordinator.getInstance().otvoriPlacanjeDialog();
            }
        });
    }

    public GlavnaForma getGlavnaForma() {
        return glavnaForma;
    }

}

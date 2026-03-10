package controller;

import cordinator.MainCordinator;
import domain.SportskiObjekat;
import domain.Trening;
import forme.izaberiTreningDialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import komunikacija.Komunikacija;

public class IzaberiTreningController {

    private final izaberiTreningDialog dialog;
    private List<Trening> treninzi;

    public IzaberiTreningController(izaberiTreningDialog dialog) {
        this.dialog = dialog;
        this.treninzi = new ArrayList<>();
        popuniCBTrening();
        addActionListeners();
    }

    public void otvori() {
        if (MainCordinator.getInstance().getIzabraniSportskiObjekat() == null) {
            return;
        }
        dialog.setTitle("Izaberi trening - TrainTime");
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(dialog.getParent());
        dialog.setVisible(true);
    }

    private void popuniCBTrening() {
        try {
            SportskiObjekat izabraniObjekat = MainCordinator.getInstance().getIzabraniSportskiObjekat();
            if (izabraniObjekat == null) {
                JOptionPane.showMessageDialog(dialog, "Prvo izaberite sportski objekat.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }

            treninzi = Komunikacija.getInstance().getTreninziZaObjekat(izabraniObjekat);
            for (Trening trening : treninzi) {
                dialog.getCmbNazivTreninga().addItem(trening);
            }

            if (!treninzi.isEmpty()) {
                postaviDetaljeTreninga((Trening) dialog.getCmbNazivTreninga().getSelectedItem());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(dialog, e.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addActionListeners() {
        dialog.cmbNazivTreningaAddActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Trening trening = (Trening) dialog.getCmbNazivTreninga().getSelectedItem();
                postaviDetaljeTreninga(trening);
            }
        });

        dialog.izaberiTreningAddActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Trening izabraniTrening = (Trening) dialog.getCmbNazivTreninga().getSelectedItem();
                if (izabraniTrening == null) {
                    JOptionPane.showMessageDialog(dialog, "Nije izabran trening.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                MainCordinator.getInstance().setIzabraniTrening(izabraniTrening);
                MainCordinator.getInstance().setIzabraniTermin(null);
                MainCordinator.getInstance()
                        .getGlavnaFormaController()
                        .getGlavnaForma()
                        .setTxtTrening(izabraniTrening.getNaziv());
                MainCordinator.getInstance()
                        .getGlavnaFormaController()
                        .getGlavnaForma()
                        .setTxtTermin("termin");

                dialog.dispose();
            }
        });
    }

    private void postaviDetaljeTreninga(Trening trening) {
        if (trening == null) {
            dialog.getOpisTxtArea().setText("");
            dialog.getTrajanjeMinLbl().setText("Trajanje -");
            return;
        }

        dialog.getOpisTxtArea().setText(trening.getOpis());
        dialog.getTrajanjeMinLbl().setText("Trajanje - " + trening.getTrajanjeMin() + " minuta");
    }
}

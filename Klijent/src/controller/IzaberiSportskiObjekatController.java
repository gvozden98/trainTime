package controller;

import cordinator.MainCordinator;
import domain.SportskiObjekat;
import forme.IzaberiSportskiObjekatDialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import komunikacija.Komunikacija;

public class IzaberiSportskiObjekatController {

    private final IzaberiSportskiObjekatDialog dialog;

    List<SportskiObjekat> sportskiObjekti;

    public IzaberiSportskiObjekatController(IzaberiSportskiObjekatDialog dialog) {
        this.dialog = dialog;
        sportskiObjekti = new ArrayList<>();
        popuniCBSportskiObjekat();
        addActionListeners();
    }

    public void otvori() {
        dialog.setTitle("Izaberi sportski objekat - TrainTime");
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(dialog.getParent());
        dialog.setVisible(true);
    }

    private void popuniCBSportskiObjekat() {
        try {
            sportskiObjekti = Komunikacija.getInstance().getAllSportskiObjekti();

            for (SportskiObjekat sportskiObjekat : sportskiObjekti) {
                dialog.getCmbSportskiObjekat().addItem(sportskiObjekat);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(dialog, e.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addActionListeners() {
        dialog.fillFieldsBasedOnCMBSelect(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onCMBSelect();
            }

            public void onCMBSelect() {
                SportskiObjekat objekat = (SportskiObjekat) dialog.getCmbSportskiObjekat().getSelectedItem();
                dialog.getAdresaLbl().setText(objekat.getAdresa());
                dialog.getOpisTxtArea().setText(objekat.getOpis());

                int scale = 100;
                JProgressBar jProgressBar = dialog.getjProgressBar1();
                Double vrednostOcene = objekat.getOcena().getVrednost();

                jProgressBar.setValue((int) Math.round(vrednostOcene * scale));
                jProgressBar.setStringPainted(true);
                jProgressBar.setString(String.format("%.2f / 5.00", vrednostOcene));
            }
        });

        dialog.izaberiObjekatAddActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onIzaberiObjekat();
            }

            public void onIzaberiObjekat() {
                SportskiObjekat izabraniObjekat = (SportskiObjekat) dialog.getCmbSportskiObjekat().getSelectedItem();
                if (izabraniObjekat == null) {
                    JOptionPane.showMessageDialog(dialog, "Nije izabran sportski objekat.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                MainCordinator.getInstance().setIzabraniSportskiObjekat(izabraniObjekat);
                MainCordinator.getInstance().setIzabraniTrening(null);
                MainCordinator.getInstance().setIzabraniTermin(null);
                MainCordinator.getInstance()
                        .getGlavnaFormaController()
                        .getGlavnaForma()
                        .setTxtObjekat(izabraniObjekat.getNaziv());
                MainCordinator.getInstance()
                        .getGlavnaFormaController()
                        .getGlavnaForma()
                        .setTxtTrening("trening");
                MainCordinator.getInstance()
                        .getGlavnaFormaController()
                        .getGlavnaForma()
                        .setTxtTermin("termin");

                dialog.dispose();
            }
        });
    }
}

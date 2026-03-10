package controller;

import cordinator.MainCordinator;
import domain.Ocena;
import domain.Rezervacija;
import enums.TipOcene;
import forme.IzaberiOcenuDialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import javax.swing.JOptionPane;
import komunikacija.Komunikacija;

public class IzaberiOcenuController {

    private final IzaberiOcenuDialog dialog;
    private final Rezervacija rezervacija;

    public IzaberiOcenuController(IzaberiOcenuDialog dialog, Rezervacija rezervacija) {
        this.dialog = dialog;
        this.rezervacija = rezervacija;
        addActionListeners();
    }

    public void otvori() {
        dialog.setTitle("Izaberi ocenu - TrainTime");
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(dialog.getParent());
        dialog.setVisible(true);
    }

    private void addActionListeners() {
        dialog.sliderOceneAddChangeListener(e -> dialog.osveziPrikazOcene());

        dialog.izaberiOcenuAddActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sacuvajOcenu();
            }
        });
    }

    private void sacuvajOcenu() {
        try {
            Ocena ocena = new Ocena();
            ocena.setRezervacija(rezervacija);
            ocena.setTipOcene(TipOcene.KORISNIK_OBJEKAT);
            ocena.setSportskiObjekat(rezervacija.getTermin().getSportskiObjekat());
            ocena.setKorisnik(MainCordinator.getInstance().getUlogovan());
            ocena.setVrednost((double) dialog.getIzabranaOcena());
            ocena.setKomentar(dialog.getKomentar());
            ocena.setVremeKreiranja(LocalDateTime.now());

            Komunikacija.getInstance().sacuvajOcenu(ocena);
            MainCordinator.getInstance().getGlavnaFormaController().osveziRezervacije();
            JOptionPane.showMessageDialog(dialog, "Ocena je uspesno sacuvana.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(dialog, e.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
        }
    }
}

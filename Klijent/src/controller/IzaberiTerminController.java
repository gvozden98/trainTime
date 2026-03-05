package controller;

import cordinator.MainCordinator;
import domain.SportskiObjekat;
import domain.Termin;
import domain.Trening;
import enums.StatusTermina;
import forme.IzaberiTerminDialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import komunikacija.Komunikacija;

public class IzaberiTerminController {

    private final IzaberiTerminDialog dialog;
    private List<Termin> termini;
    private Termin poslednjiAktivanTermin;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public IzaberiTerminController(IzaberiTerminDialog dialog) {
        this.dialog = dialog;
        this.termini = new ArrayList<>();
        popuniPodatke();
        addActionListeners();
    }

    public void otvori() {
        dialog.setTitle("Izaberi termin - TrainTime");
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(dialog.getParent());
        dialog.setVisible(true);
    }

    private void popuniPodatke() {
        try {
            SportskiObjekat sportskiObjekat = MainCordinator.getInstance().getIzabraniSportskiObjekat();
            Trening trening = MainCordinator.getInstance().getIzabraniTrening();

            if (sportskiObjekat == null) {
                JOptionPane.showMessageDialog(dialog, "Prvo izaberite sportski objekat.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (trening == null) {
                JOptionPane.showMessageDialog(dialog, "Prvo izaberite trening.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }

            dialog.getObjekatLbl().setText(sportskiObjekat.getNaziv());
            dialog.getTreningLbl().setText(trening.getNaziv());

            Termin kriterijum = new Termin();
            kriterijum.setSportskiObjekat(sportskiObjekat);
            kriterijum.setTrening(trening);

            termini = Komunikacija.getInstance().getTerminiZaObjekatITrening(kriterijum);
            for (Termin termin : termini) {
                dialog.getCmbTermini().addItem(termin);
            }

            for (Termin termin : termini) {
                if (termin.getStatusTermina() == StatusTermina.AKTIVAN) {
                    poslednjiAktivanTermin = termin;
                    break;
                }
            }

            if (poslednjiAktivanTermin != null) {
                dialog.getCmbTermini().setSelectedItem(poslednjiAktivanTermin);
                postaviPodatkeTermina(poslednjiAktivanTermin);
            } else if (!termini.isEmpty()) {
                postaviPodatkeTermina(termini.get(0));
            } else {
                dialog.getPocetakLbl().setText("Pocetak");
                dialog.getKrajLbl().setText("Kraj");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(dialog, e.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addActionListeners() {
        dialog.cmbTerminiAddActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Termin termin = (Termin) dialog.getCmbTermini().getSelectedItem();
                if (termin == null) {
                    return;
                }

                if (termin.getStatusTermina() != StatusTermina.AKTIVAN) {
                    JOptionPane.showMessageDialog(dialog, "Moguce je izabrati samo aktivan termin.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    if (poslednjiAktivanTermin != null) {
                        dialog.getCmbTermini().setSelectedItem(poslednjiAktivanTermin);
                        postaviPodatkeTermina(poslednjiAktivanTermin);
                    }
                    return;
                }

                poslednjiAktivanTermin = termin;
                postaviPodatkeTermina(termin);
            }
        });

        dialog.izaberiTerminAddActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Termin termin = (Termin) dialog.getCmbTermini().getSelectedItem();
                if (termin == null) {
                    JOptionPane.showMessageDialog(dialog, "Nije izabran termin.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (termin.getStatusTermina() != StatusTermina.AKTIVAN) {
                    JOptionPane.showMessageDialog(dialog, "Moguce je izabrati samo aktivan termin.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                MainCordinator.getInstance().setIzabraniTermin(termin);
                MainCordinator.getInstance()
                        .getGlavnaFormaController()
                        .getGlavnaForma()
                        .setTxtTermin(termin.toString());

                dialog.dispose();
            }
        });
    }

    private void postaviPodatkeTermina(Termin termin) {
        dialog.getPocetakLbl().setText(format(termin.getPocetak()));
        dialog.getKrajLbl().setText(format(termin.getKraj()));
    }

    private String format(java.time.LocalDateTime vreme) {
        if (vreme == null) {
            return "-";
        }
        return vreme.format(formatter);
    }
}

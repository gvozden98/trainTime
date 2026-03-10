package controller;

import cordinator.MainCordinator;
import domain.Rezervacija;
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
import komunikacija.IzmeniRezervacijuRequest;

public class IzaberiTerminController {

    private final IzaberiTerminDialog dialog;
    private List<Termin> termini;
    private Termin poslednjiDozvoljeniTermin;
    private Termin terminVezanZaRezervaciju;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public IzaberiTerminController(IzaberiTerminDialog dialog) {
        this.dialog = dialog;
        this.termini = new ArrayList<>();
        popuniPodatke();
        addActionListeners();
    }

    public void otvori() {
        if (MainCordinator.getInstance().getIzabraniSportskiObjekat() == null
                || MainCordinator.getInstance().getIzabraniTrening() == null) {
            return;
        }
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

            dialog.getCmbTermini().removeAllItems();
            List<Termin> sviTermini = Komunikacija.getInstance().getTerminiZaObjekatITrening(kriterijum);
            Rezervacija rezervacijaZaIzmenu = MainCordinator.getInstance().getRezervacijaZaIzmenu();
            terminVezanZaRezervaciju = rezervacijaZaIzmenu != null ? rezervacijaZaIzmenu.getTermin() : null;
            Termin terminIzListe = pronadjiPoId(terminVezanZaRezervaciju, sviTermini);

            termini = new ArrayList<>();
            for (Termin termin : sviTermini) {
                if (jeTerminVezanZaRezervaciju(termin) || termin.getStatusTermina() == StatusTermina.AKTIVAN) {
                    termini.add(termin);
                    dialog.getCmbTermini().addItem(termin);
                }
            }

            Termin inicijalnoSelektovan = terminIzListe != null ? terminIzListe : pronadjiPrviAktivan(termini);
            if (inicijalnoSelektovan == null && !termini.isEmpty()) {
                inicijalnoSelektovan = termini.get(0);
            }

            if (inicijalnoSelektovan != null) {
                poslednjiDozvoljeniTermin = inicijalnoSelektovan;
                dialog.getCmbTermini().setSelectedItem(inicijalnoSelektovan);
                postaviPodatkeTermina(inicijalnoSelektovan);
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

                if (!dozvoljenTermin(termin)) {
                    JOptionPane.showMessageDialog(dialog, "Moguce je izabrati samo slobodan termin.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    if (poslednjiDozvoljeniTermin != null) {
                        dialog.getCmbTermini().setSelectedItem(poslednjiDozvoljeniTermin);
                        postaviPodatkeTermina(poslednjiDozvoljeniTermin);
                    }
                    return;
                }

                poslednjiDozvoljeniTermin = termin;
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
                if (!dozvoljenTermin(termin)) {
                    JOptionPane.showMessageDialog(dialog, "Moguce je izabrati samo slobodan termin.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Rezervacija rezervacijaZaIzmenu = MainCordinator.getInstance().getRezervacijaZaIzmenu();
                if (rezervacijaZaIzmenu != null) {
                    izmeniRezervaciju(rezervacijaZaIzmenu, termin);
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

    private boolean dozvoljenTermin(Termin termin) {
        return termin != null
                && (termin.getStatusTermina() == StatusTermina.AKTIVAN || jeTerminVezanZaRezervaciju(termin));
    }

    private boolean jeTerminVezanZaRezervaciju(Termin termin) {
        if (terminVezanZaRezervaciju == null || termin == null) {
            return false;
        }
        Long terminId = termin.getId();
        Long idVezanogTermina = terminVezanZaRezervaciju.getId();
        return terminId != null && terminId.equals(idVezanogTermina);
    }

    private Termin pronadjiPoId(Termin trazeniTermin, List<Termin> listaTermina) {
        if (trazeniTermin == null || trazeniTermin.getId() == null) {
            return null;
        }

        for (Termin termin : listaTermina) {
            if (termin != null && termin.getId() != null && termin.getId().equals(trazeniTermin.getId())) {
                return termin;
            }
        }
        return null;
    }

    private Termin pronadjiPrviAktivan(List<Termin> listaTermina) {
        for (Termin termin : listaTermina) {
            if (termin != null && termin.getStatusTermina() == StatusTermina.AKTIVAN) {
                return termin;
            }
        }
        return null;
    }

    private void izmeniRezervaciju(Rezervacija staraRezervacija, Termin noviTermin) {
        Termin stariTermin = staraRezervacija != null ? staraRezervacija.getTermin() : null;
        if (stariTermin != null
                && stariTermin.getId() != null
                && noviTermin.getId() != null
                && stariTermin.getId().equals(noviTermin.getId())) {
            MainCordinator.getInstance().setRezervacijaZaIzmenu(null);
            JOptionPane.showMessageDialog(dialog, "Izabrali ste isti termin. Nema izmena.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            return;
        }

        try {
            IzmeniRezervacijuRequest request = new IzmeniRezervacijuRequest(
                    staraRezervacija,
                    noviTermin
            );
            Komunikacija.getInstance().izmeniRezervaciju(request);

            MainCordinator.getInstance().setRezervacijaZaIzmenu(null);
            MainCordinator.getInstance().setIzabraniTermin(noviTermin);
            MainCordinator.getInstance().getGlavnaFormaController().osveziRezervacije();
            MainCordinator.getInstance().getGlavnaFormaController().getGlavnaForma().getjTabbedPane1().setSelectedIndex(1);

            JOptionPane.showMessageDialog(dialog, "Rezervacija je uspesno izmenjena.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String format(java.time.LocalDateTime vreme) {
        if (vreme == null) {
            return "-";
        }
        return vreme.format(formatter);
    }
}

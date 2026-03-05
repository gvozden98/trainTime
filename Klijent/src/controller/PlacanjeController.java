package controller;

import cordinator.MainCordinator;
import domain.Racun;
import domain.Rezervacija;
import domain.StavkaRacuna;
import domain.Termin;
import enums.NacinPlacanja;
import forme.PlacanjeDialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;
import komunikacija.Komunikacija;
import komunikacija.KreirajRezervacijuRequest;
import komunikacija.KreirajRezervacijuResponse;

public class PlacanjeController {

    private final PlacanjeDialog dialog;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public PlacanjeController(PlacanjeDialog dialog) {
        this.dialog = dialog;
        pripremiPrikaz();
        addActionListeners();
    }

    public void otvori() {
        if (MainCordinator.getInstance().getIzabraniSportskiObjekat() == null
                || MainCordinator.getInstance().getIzabraniTrening() == null
                || MainCordinator.getInstance().getIzabraniTermin() == null) {
            JOptionPane.showMessageDialog(dialog, "Prvo izaberite objekat, trening i termin.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        dialog.setTitle("Placanje - TrainTime");
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(dialog.getParent());
        dialog.setVisible(true);
    }

    private void pripremiPrikaz() {
        Termin termin = MainCordinator.getInstance().getIzabraniTermin();
        boolean online = MainCordinator.getInstance().getGlavnaFormaController().getGlavnaForma().isPlacanjeOnlineSelektovano();

        LocalDateTime sada = LocalDateTime.now();
        dialog.setRezervacijaIdTekst("Rezervacija ID: bice dodeljen");
        dialog.setVremeKreiranjaTekst("Vreme kreiranja: " + format(sada));
        dialog.setBrojRacunaTekst("Broj racuna: R-" + sada.getYear() + "-0001");

        dialog.setStavkaRbTekst("rb: 1");
        dialog.setStavkaNacinPlacanjaTekst("nacin placanja: " + (online ? NacinPlacanja.ONLINE : NacinPlacanja.U_OBJEKTU));
        dialog.setStavkaPopustTekst("popust: 0.00");
        dialog.setStavkaIznosTekst("iznos: " + (termin != null && termin.getCena() != null ? String.format("%.2f", termin.getCena()) : "0.00"));

        dialog.setPotrebniPodaciEnabled(online);
    }

    private void addActionListeners() {
        dialog.platiAddActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                plati();
            }
        });
    }

    private void plati() {
        try {
            boolean online = MainCordinator.getInstance().getGlavnaFormaController().getGlavnaForma().isPlacanjeOnlineSelektovano();
            if (online && !validniPodaciZaKarticu()) {
                JOptionPane.showMessageDialog(dialog, "Unesite broj kartice, datum isteka i CCV.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }

            KreirajRezervacijuRequest request = new KreirajRezervacijuRequest(
                    MainCordinator.getInstance().getIzabraniTermin(),
                    MainCordinator.getInstance().getUlogovan(),
                    online
            );
            KreirajRezervacijuResponse response = Komunikacija.getInstance().kreirajRezervaciju(request);

            Rezervacija rezervacija = response.getRezervacija();
            Racun racun = response.getRacun();
            StavkaRacuna stavkaRacuna = response.getStavkaRacuna();

            Termin izabraniTermin = MainCordinator.getInstance().getIzabraniTermin();
            String nazivObjekta = MainCordinator.getInstance().getIzabraniSportskiObjekat() != null
                    ? MainCordinator.getInstance().getIzabraniSportskiObjekat().getNaziv() : "-";
            String nazivTreninga = MainCordinator.getInstance().getIzabraniTrening() != null
                    ? MainCordinator.getInstance().getIzabraniTrening().getNaziv() : "-";
            String terminTekst = formatTerminZaPrikaz(izabraniTermin);

            String statusTekst = rezervacija.getStatusRezervacije() != null
                    ? rezervacija.getStatusRezervacije().name().replace('_', ' ')
                    : "-";

            String tekst = terminTekst
                    + " | " + nazivTreninga
                    + " | " + nazivObjekta
                    + " | " + statusTekst;

            MainCordinator.getInstance().getGlavnaFormaController().getGlavnaForma().dodajRezervacijuUTabelu(tekst);
            MainCordinator.getInstance().setIzabraniTermin(null);
            MainCordinator.getInstance().getGlavnaFormaController().getGlavnaForma().setTxtTermin("termin");
            MainCordinator.getInstance().getGlavnaFormaController().getGlavnaForma().getjTabbedPane1().setSelectedIndex(1);
            dialog.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validniPodaciZaKarticu() {
        return !dialog.getBrojKartice().isEmpty()
                && !dialog.getDatumIsteka().isEmpty()
                && !dialog.getCcv().isEmpty();
    }

    private String format(LocalDateTime vreme) {
        if (vreme == null) {
            return "-";
        }
        return vreme.format(formatter);
    }

    private String formatTerminZaPrikaz(Termin termin) {
        if (termin == null || termin.getPocetak() == null || termin.getKraj() == null) {
            return "-";
        }
        return termin.getPocetak().format(formatter) + " - " + termin.getKraj().format(timeFormatter);
    }
}

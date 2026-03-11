package controller;

import domain.Administrator;
import domain.Rezervacija;
import domain.Termin;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import forms.ServerskaForma;
import server.Server;

public class ServerskaFormaController {

    private final ServerskaForma serverskaForma;
    private final Administrator administrator;
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private List<Rezervacija> rezervacijeNaCekanju = new ArrayList<>();
    private volatile boolean osvezavanjeRezervacijaPokrenuto;
    private Thread nitZaOsvezavanjeRezervacija;
    private Server server;

    public ServerskaFormaController(ServerskaForma serverskaForma, Administrator administrator) {
        this.serverskaForma = serverskaForma;
        this.administrator = administrator;
        addActionListeners();
        addWindowListener();
    }

    public void otvori() {
        inicijalizujFormu();
        pokreniServer();
        ucitajRezervacijeNaCekanju();
        pokreniAutomatskoOsvezavanjeRezervacija();
        serverskaForma.setVisible(true);
    }

    private void inicijalizujFormu() {
        String nazivObjekta = administrator != null && administrator.getSportskiObjekat() != null
                && administrator.getSportskiObjekat().getNaziv() != null
                ? administrator.getSportskiObjekat().getNaziv()
                : "";
        serverskaForma.setTitle("TrainTime - Server" + (nazivObjekta.isEmpty() ? "" : " (" + nazivObjekta + ")"));
    }

    private void pokreniServer() {
        if (server != null && server.isAlive()) {
            return;
        }

        server = new Server();
        server.start();
    }

    private void addActionListeners() {
        serverskaForma.odobriAddActionListener(e -> obradiSelektovanuRezervaciju(true));
        serverskaForma.odbijAddActionListener(e -> obradiSelektovanuRezervaciju(false));
    }

    private void addWindowListener() {
        serverskaForma.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                zaustaviPozadinskeProcese();
            }
        });
    }

    private synchronized void zaustaviPozadinskeProcese() {
        zaustaviAutomatskoOsvezavanjeRezervacija();
        zaustaviServer();
    }

    private void zaustaviAutomatskoOsvezavanjeRezervacija() {
        osvezavanjeRezervacijaPokrenuto = false;
        if (nitZaOsvezavanjeRezervacija != null) {
            nitZaOsvezavanjeRezervacija.interrupt();
            nitZaOsvezavanjeRezervacija = null;
        }
    }

    private void zaustaviServer() {
        if (server != null) {
            server.stopServer();
            server = null;
        }
    }

    private void pokreniAutomatskoOsvezavanjeRezervacija() {
        if (nitZaOsvezavanjeRezervacija != null && nitZaOsvezavanjeRezervacija.isAlive()) {
            return;
        }

        osvezavanjeRezervacijaPokrenuto = true;
        nitZaOsvezavanjeRezervacija = new Thread(() -> {
            while (osvezavanjeRezervacijaPokrenuto) {
                try {
                    Thread.sleep(5000);
                    if (!osvezavanjeRezervacijaPokrenuto) {
                        break;
                    }
                    osveziRezervacijeNaCekanjuBezBlokiranjaUI();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        nitZaOsvezavanjeRezervacija.setDaemon(true);
        nitZaOsvezavanjeRezervacija.start();
    }

    private void osveziRezervacijeNaCekanjuBezBlokiranjaUI() {
        try {
            if (!imaPrijavljenogAdministratora()) {
                return;
            }

            List<Rezervacija> noveRezervacije = ServerController.getInstance().nadjiRezervacijeNaCekanjuZaObjekat(administrator);
            List<String> tekstoviRezervacija = formatirajRezervacije(noveRezervacije);
            SwingUtilities.invokeLater(() -> {
                rezervacijeNaCekanju = new ArrayList<>(noveRezervacije);
                serverskaForma.postaviRezervacijeUListi(tekstoviRezervacija);
            });
        } catch (Exception e) {
            System.out.println("Greska prilikom osvezavanja rezervacija: " + e.getMessage());
        }
    }

    private void ucitajRezervacijeNaCekanju() {
        try {
            if (!imaPrijavljenogAdministratora()) {
                rezervacijeNaCekanju = new ArrayList<>();
                serverskaForma.postaviRezervacijeUListi(new ArrayList<>());
                return;
            }

            rezervacijeNaCekanju = ServerController.getInstance().nadjiRezervacijeNaCekanjuZaObjekat(administrator);
            List<String> tekstoviRezervacija = formatirajRezervacije(rezervacijeNaCekanju);
            serverskaForma.postaviRezervacijeUListi(tekstoviRezervacija);
        } catch (Exception e) {
            rezervacijeNaCekanju = new ArrayList<>();
            serverskaForma.postaviRezervacijeUListi(new ArrayList<>());
            JOptionPane.showMessageDialog(serverskaForma, e.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
        }
    }

    private List<String> formatirajRezervacije(List<Rezervacija> rezervacije) {
        List<String> tekstoviRezervacija = new ArrayList<>();
        for (Rezervacija rezervacija : rezervacije) {
            tekstoviRezervacija.add(formatirajRezervaciju(rezervacija));
        }
        return tekstoviRezervacija;
    }

    private void obradiSelektovanuRezervaciju(boolean odobriRezervaciju) {
        if (!imaPrijavljenogAdministratora()) {
            JOptionPane.showMessageDialog(serverskaForma, "Administrator nije prijavljen.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selektovaniIndeks = serverskaForma.getSelektovaniIndeksRezervacije();
        if (selektovaniIndeks < 0 || selektovaniIndeks >= rezervacijeNaCekanju.size()) {
            JOptionPane.showMessageDialog(serverskaForma, "Izaberite rezervaciju iz liste.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Rezervacija rezervacija = rezervacijeNaCekanju.get(selektovaniIndeks);
        try {
            if (odobriRezervaciju) {
                ServerController.getInstance().odobriRezervaciju(rezervacija, administrator);
                JOptionPane.showMessageDialog(serverskaForma, "Rezervacija je uspesno odobrena.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
            } else {
                String komentar = serverskaForma.getKomentar();
                ServerController.getInstance().odbijRezervaciju(rezervacija, administrator, komentar);
                JOptionPane.showMessageDialog(serverskaForma, "Rezervacija je uspesno odbijena.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
            }

            serverskaForma.ocistiKomentar();
            ucitajRezervacijeNaCekanju();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(serverskaForma, e.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean imaPrijavljenogAdministratora() {
        return administrator != null
                && administrator.getId() != null
                && administrator.getSportskiObjekat() != null
                && administrator.getSportskiObjekat().getId() != null;
    }

    private String formatirajRezervaciju(Rezervacija rezervacija) {
        Termin termin = rezervacija != null ? rezervacija.getTermin() : null;
        String nazivObjekta = "-";
        String nazivTreninga = "-";
        String statusRezervacije = "-";

        if (termin != null && termin.getSportskiObjekat() != null && termin.getSportskiObjekat().getNaziv() != null) {
            nazivObjekta = termin.getSportskiObjekat().getNaziv();
        }
        if (termin != null && termin.getTrening() != null && termin.getTrening().getNaziv() != null) {
            nazivTreninga = termin.getTrening().getNaziv();
        }
        if (rezervacija != null && rezervacija.getStatusRezervacije() != null) {
            statusRezervacije = rezervacija.getStatusRezervacije().name().replace('_', ' ');
        }

        return "Rez#" + (rezervacija != null && rezervacija.getId() != null ? rezervacija.getId() : "-")
                + " | " + nazivObjekta
                + " | " + nazivTreninga
                + " | " + formatirajTermin(termin)
                + " | " + statusRezervacije;
    }

    private String formatirajTermin(Termin termin) {
        if (termin == null) {
            return "-";
        }

        LocalDateTime pocetak = termin.getPocetak();
        LocalDateTime kraj = termin.getKraj();
        if (pocetak == null || kraj == null) {
            return "-";
        }

        return pocetak.format(dateTimeFormatter) + " - " + kraj.format(timeFormatter);
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import cordinator.MainCordinator;
import domain.Korisnik;
import domain.Rezervacija;
import domain.Termin;
import enums.StatusRezervacije;
import forme.GlavnaForma;
import forme.IzaberiOcenuDialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import komunikacija.Komunikacija;

/**
 *
 * @author Ognjen
 */
public class GlavnaFormaController {

    private final GlavnaForma glavnaForma;
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private List<Rezervacija> rezervacijeUListi = new ArrayList<>();
    private List<Rezervacija> zavrseneRezervacijeUListi = new ArrayList<>();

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
                MainCordinator.getInstance().setRezervacijaZaIzmenu(null);
                MainCordinator.getInstance().otvoriIzaberiSportskiObjekatDialog();
            }
        });

        glavnaForma.izaberiTreningAddActionListner(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MainCordinator.getInstance().setRezervacijaZaIzmenu(null);
                MainCordinator.getInstance().otvoriIzaberiTreningDialog();
            }
        });

        glavnaForma.izaberiTerminAddActionListner(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MainCordinator.getInstance().setRezervacijaZaIzmenu(null);
                MainCordinator.getInstance().otvoriIzaberiTerminDialog();
            }
        });

        glavnaForma.rezervisiAddActionListner(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MainCordinator.getInstance().setRezervacijaZaIzmenu(null);
                MainCordinator.getInstance().otvoriPlacanjeDialog();
            }
        });

        glavnaForma.getjTabbedPane1().addChangeListener(e -> {
            String nazivSelektovanogTaba = glavnaForma.getNazivSelektovanogTaba();
            if ("Rezervacije".equals(nazivSelektovanogTaba) || "Istorija".equals(nazivSelektovanogTaba)) {
                ucitajRezervacijeUlogovanogKorisnika();
            }
        });

        glavnaForma.otkaziRezervacijuAddActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                otkaziSelektovanuRezervaciju();
            }
        });

        glavnaForma.izmeniRezervacijuAddActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                izmeniSelektovanuRezervaciju();
            }
        });
        
        glavnaForma.oceniObjekatAddActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                oceniSelektovanuZavrsenuRezervaciju();
            }
        });
    }

    private void ucitajRezervacijeUlogovanogKorisnika() {
        try {
            List<Rezervacija> rezervacije = Komunikacija.getInstance()
                    .getRezervacijeZaKorisnika(MainCordinator.getInstance().getUlogovan());
            rezervacijeUListi = new ArrayList<>();
            zavrseneRezervacijeUListi = new ArrayList<>();

            List<String> tekstoviAktivnihRezervacija = new ArrayList<>();
            List<String> tekstoviZavrsenihRezervacija = new ArrayList<>();
            for (Rezervacija rezervacija : rezervacije) {
                if (jeIstorijskaRezervacija(rezervacija)) {
                    zavrseneRezervacijeUListi.add(rezervacija);
                    tekstoviZavrsenihRezervacija.add(formatirajRezervaciju(rezervacija));
                } else {
                    rezervacijeUListi.add(rezervacija);
                    tekstoviAktivnihRezervacija.add(formatirajRezervaciju(rezervacija));
                }
            }

            glavnaForma.postaviRezervacijeUListi(tekstoviAktivnihRezervacija);
            glavnaForma.postaviZavrseneRezervacijeUListi(tekstoviZavrsenihRezervacija);
        } catch (Exception e) {
            rezervacijeUListi = new ArrayList<>();
            zavrseneRezervacijeUListi = new ArrayList<>();
            glavnaForma.postaviRezervacijeUListi(new ArrayList<>());
            glavnaForma.postaviZavrseneRezervacijeUListi(new ArrayList<>());
            JOptionPane.showMessageDialog(glavnaForma, e.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void otkaziSelektovanuRezervaciju() {
        int selektovaniIndeks = glavnaForma.getSelektovaniIndeksRezervacije();
        if (selektovaniIndeks < 0 || selektovaniIndeks >= rezervacijeUListi.size()) {
            JOptionPane.showMessageDialog(glavnaForma, "Izaberite rezervaciju koju zelite da otkazete.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Rezervacija rezervacija = rezervacijeUListi.get(selektovaniIndeks);
        try {
            Komunikacija.getInstance().otkaziRezervaciju(rezervacija);
            ucitajRezervacijeUlogovanogKorisnika();
            JOptionPane.showMessageDialog(glavnaForma, "Rezervacija je uspesno otkazana.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(glavnaForma, e.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void izmeniSelektovanuRezervaciju() {
        int selektovaniIndeks = glavnaForma.getSelektovaniIndeksRezervacije();
        if (selektovaniIndeks < 0 || selektovaniIndeks >= rezervacijeUListi.size()) {
            JOptionPane.showMessageDialog(glavnaForma, "Izaberite rezervaciju koju zelite da izmenite.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Rezervacija rezervacija = rezervacijeUListi.get(selektovaniIndeks);
        Termin termin = rezervacija != null ? rezervacija.getTermin() : null;
        if (termin == null || termin.getSportskiObjekat() == null || termin.getTrening() == null) {
            JOptionPane.showMessageDialog(glavnaForma, "Nedostaju podaci o objektu, treningu ili terminu rezervacije.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        MainCordinator.getInstance().setIzabraniSportskiObjekat(termin.getSportskiObjekat());
        MainCordinator.getInstance().setIzabraniTrening(termin.getTrening());
        MainCordinator.getInstance().setIzabraniTermin(termin);
        MainCordinator.getInstance().setRezervacijaZaIzmenu(rezervacija);

        MainCordinator.getInstance().otvoriIzaberiTerminDialog();
    }
    
    private void oceniSelektovanuZavrsenuRezervaciju() {
        int selektovaniIndeks = glavnaForma.getSelektovaniIndeksZavrseneRezervacije();
        if (selektovaniIndeks < 0 || selektovaniIndeks >= zavrseneRezervacijeUListi.size()) {
            JOptionPane.showMessageDialog(glavnaForma, "Izaberite zavrsenu rezervaciju koju zelite da ocenite.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Rezervacija rezervacija = zavrseneRezervacijeUListi.get(selektovaniIndeks);
        if (rezervacija != null && rezervacija.getStatusRezervacije() == StatusRezervacije.OCENJENA) {
            JOptionPane.showMessageDialog(glavnaForma, "Ova rezervacija je vec ocenjena.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (rezervacija == null || rezervacija.getTermin() == null || rezervacija.getTermin().getSportskiObjekat() == null) {
            JOptionPane.showMessageDialog(glavnaForma, "Nedostaju podaci o objektu za ocenjivanje.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        IzaberiOcenuController ocenaController = new IzaberiOcenuController(
                new IzaberiOcenuDialog(glavnaForma, true),
                rezervacija
        );
        ocenaController.otvori();
    }
    
    private boolean jeIstorijskaRezervacija(Rezervacija rezervacija) {
        if (rezervacija == null || rezervacija.getStatusRezervacije() == null) {
            return false;
        }
        return rezervacija.getStatusRezervacije() == StatusRezervacije.ZAVRSENA
                || rezervacija.getStatusRezervacije() == StatusRezervacije.OCENJENA;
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

    public GlavnaForma getGlavnaForma() {
        return glavnaForma;
    }

    public void osveziRezervacije() {
        ucitajRezervacijeUlogovanogKorisnika();
    }

}

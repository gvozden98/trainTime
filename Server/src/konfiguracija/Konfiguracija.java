package konfiguracija;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class Konfiguracija {

    private static Konfiguracija instance;
    private Properties konfiguracija;

    private Konfiguracija() {

        try {
            konfiguracija = new Properties();
            konfiguracija.load(new FileInputStream("C:/Users/Ognjen/Documents/Fakultet/PS/deveta_godina_faksa/PS_Vezbanje_Rokovi/Seminarski2026/Server/src/konfiguracija/properties.properties"));
        } catch (FileNotFoundException e) {
            System.out.println("Fajl ne postoji!" + e.getMessage());
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Greska pri ocitavanju konfiguracije!" + e.getMessage());
        }

    }

    public static Konfiguracija getInstance() {
        if (instance == null) {
            instance = new Konfiguracija();
        }
        return instance;
    }

    public String getProperty(String key) {
        return konfiguracija.getProperty(key, "n/a");
    }

    public void setProperty(String key, String value) {
        konfiguracija.setProperty(key, value);
    }

    public void sacuvajIzmene() {
        try {
            konfiguracija.store(new FileOutputStream("C:/Users/Ognjen/Documents/Fakultet/PS/deveta_godina_faksa/PS_Vezbanje_Rokovi/Seminarski2026/Server/src/konfiguracija/properties.properties"), null);
        } catch (FileNotFoundException e) {
            System.out.println("Fajl ne postoji!" + e.getMessage());
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Greska pri ocitavanju konfiguracije!" + e.getMessage());
        }
    }
}

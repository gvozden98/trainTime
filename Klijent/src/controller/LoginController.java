package controller;

import cordinator.MainCordinator;
import domain.Korisnik;
import forme.LoginDialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import komunikacija.Komunikacija;

public class LoginController {

    private final LoginDialog loginDialog;

    public LoginController(LoginDialog loginDialog) {
        this.loginDialog = loginDialog;
        addActionListeners();
    }

    private void addActionListeners() {
        loginDialog.loginAddActionListner(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prijava(e);
            }

            private void prijava(ActionEvent e) {
                String email = loginDialog.getjTextField1().getText().trim();
                String password = String.valueOf(loginDialog.getjPasswordField1().getPassword());
                Korisnik k = new Korisnik();
                k.setEmail(email);
                k.setPassword(password);
                Komunikacija.getInstance().connect();
                Korisnik ulogovan = new Korisnik();
                try {
                    ulogovan = Komunikacija.getInstance().login(k);
                    MainCordinator.getInstance().setUlogovan(ulogovan);
                    JOptionPane.showMessageDialog(loginDialog, "Uepsesno logovanje!", "Dobrodosli!", JOptionPane.INFORMATION_MESSAGE);
                    MainCordinator.getInstance().otvoriGlavnuFormu();
                    loginDialog.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(loginDialog, ex.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public void otvori() {
        loginDialog.setVisible(true);
    }

}

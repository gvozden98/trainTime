package controller;

import domain.Administrator;
import forms.LoginDialogServer;
import forms.ServerskaForma;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;

public class LoginDialogServerController {

    private final LoginDialogServer loginDialogServer;

    public LoginDialogServerController(LoginDialogServer loginDialogServer) {
        this.loginDialogServer = loginDialogServer;
        addActionListeners();
    }

    private void addActionListeners() {
        loginDialogServer.loginAddActionListner(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login(e);
            }

            private void login(ActionEvent e) {
                String email = loginDialogServer.getjTextField1().getText().trim();
                String password = String.valueOf(loginDialogServer.getjPasswordField1().getPassword());

                if (email.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(loginDialogServer, "Unesite email i sifru.", "Greska", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Administrator administrator = new Administrator();
                administrator.setEmail(email);
                administrator.setPassword(password);

                try {
                    Administrator ulogovan = ServerController.getInstance().loginAdministrator(administrator);
                    if (ulogovan == null) {
                        throw new Exception("Neispravan email ili lozinka.");
                    }

                    JOptionPane.showMessageDialog(loginDialogServer, "Uspesno logovanje!", "Dobrodosli!", JOptionPane.INFORMATION_MESSAGE);
                    ServerskaFormaController serverskaFormaController = new ServerskaFormaController(new ServerskaForma(), ulogovan);
                    serverskaFormaController.otvori();
                    loginDialogServer.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(loginDialogServer, ex.getMessage(), "Greska", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public void otvori() {
        loginDialogServer.setVisible(true);
    }
}

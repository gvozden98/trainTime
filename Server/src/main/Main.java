package main;

import controller.LoginDialogServerController;
import forms.LoginDialogServer;

/**
 *
 * @author Ognjen
 */
public class Main {

    public static void main(String[] args) {
        LoginDialogServerController loginController = new LoginDialogServerController(new LoginDialogServer(null, true));
        loginController.otvori();
    }
}

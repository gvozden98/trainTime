package controller;

import forme.IzaberiTerminDialog;

public class IzaberiTerminController {

    private final IzaberiTerminDialog dialog;

    public IzaberiTerminController(IzaberiTerminDialog dialog) {
        this.dialog = dialog;
    }

    public void otvori() {
        dialog.setTitle("Izaberi termin - TrainTime");
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(dialog.getParent());
        dialog.setVisible(true);
    }
}

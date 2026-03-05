package controller;

import forme.izaberiTreningDialog;

public class IzaberiTreningController {

    private final izaberiTreningDialog dialog;

    public IzaberiTreningController(izaberiTreningDialog dialog) {
        this.dialog = dialog;
    }

    public void otvori() {
        dialog.setTitle("Izaberi trening - TrainTime");
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(dialog.getParent());
        dialog.setVisible(true);
    }
}

package controller;

import forme.PlacanjeDialog;

public class PlacanjeController {

    private final PlacanjeDialog dialog;

    public PlacanjeController(PlacanjeDialog dialog) {
        this.dialog = dialog;
    }

    public void otvori() {
        dialog.setTitle("Placanje - TrainTime");
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(dialog.getParent());
        dialog.setVisible(true);
    }
}

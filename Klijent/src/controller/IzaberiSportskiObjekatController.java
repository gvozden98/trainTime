package controller;

import forme.IzaberiSportskiObjekatDialog;

public class IzaberiSportskiObjekatController {

    private final IzaberiSportskiObjekatDialog dialog;

    public IzaberiSportskiObjekatController(IzaberiSportskiObjekatDialog dialog) {
        this.dialog = dialog;
    }

    public void otvori() {
        dialog.setTitle("Izaberi sportski objekat - TrainTime");
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(dialog.getParent());
        dialog.setVisible(true);
    }
}

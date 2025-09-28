package fr.univartois.butinfo.ihm.controller;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;


public class InventoryController {

    private final BombermanController controller;
    private AnimationTimer timer;

    @FXML
    private Label leftAroundBomb;
    @FXML
    private Label leftRowBomb;
    @FXML
    private Label leftColumnBomb;
    @FXML
    private Label leftLargeBomb;

    public InventoryController(BombermanController controller) {
        this.controller=controller;
    }

    @FXML
    private void onClickAroundBomb() {
        controller.onClickAroundBomb();
    }
    @FXML
    private void onClickRowBomb() {
        controller.onClickRowBomb();
    }
    @FXML
    private void onClickColumnBomb() {
        controller.onClickColumnBomb();
    }
    @FXML
    private void onClickLargeBomb() {
        controller.onClickLargeBomb();
    }

    private void launchUpdate() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long l) {
                updateInventory();
            }
        };
    }

    public void updateInventory() {;
        leftAroundBomb.setText(String.valueOf(controller.getNbAroundBomb()));
        leftRowBomb.setText(String.valueOf(controller.getNbRowBomb()));
        leftColumnBomb.setText(String.valueOf(controller.getNbColumnBomb()));
        leftLargeBomb.setText(String.valueOf(controller.getNbLargeBomb()));
    }
}

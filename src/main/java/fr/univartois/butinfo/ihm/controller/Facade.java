package fr.univartois.butinfo.ihm.controller;

import fr.univartois.butinfo.ihm.model.Bomb;
import fr.univartois.butinfo.ihm.model.Enemy;
import fr.univartois.butinfo.ihm.model.Player;
import fr.univartois.butinfo.ihm.model.TypeBomb;
import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.scene.control.Label;
import javafx.util.Duration;

import java.util.List;

public class Facade {
    private final BombermanController controller;
    private AnimationTimer timer;

    public Facade(BombermanController controller) {
        this.controller=controller;
    }


    public void setSubTitle(String s) {
        Label subTitle = controller.getSubTitle();
        subTitle.setText(s);
        PauseTransition pauseTransition = new PauseTransition(Duration.seconds(5));
        pauseTransition.setOnFinished(event -> subTitle.setText(""));
        pauseTransition.play();
    }

    public void launchMonitorGame() {
        timer = new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long l) {
                // 500ms
                long interval = 500_000_000;
                if (l - lastUpdate > interval) {
                    if (checkStatusGame()) stop();
                    lastUpdate = l;
                }
            }
        };
        timer.start();
    }

    public void stopMonitorGame() {
        timer.stop();
    }

    public boolean checkStatusGame() {
        Player player = controller.getPlayer();
        if (player.getHealth() <= 0) {
            controller.gameOver();
            return true;
        }
        int nbEnemies = controller.getNbEnemies();
        if (nbEnemies == 0) {
            controller.nextLevel();
            setSubTitle("Bravo ! Voici le prochain niveau !");
            return true;
        }
        return false;
    }

    public void putBomb() {
        int bombLeft = bombLeft(controller.getBombSelected());
        if(bombLeft<=0) {
            setSubTitle("Vous n'avez plus assez de "+controller.getBombSelected().name().toLowerCase()+" bomb");
            return;
        }
        new Bomb(controller);
    }


    private int bombLeft(TypeBomb typeBomb) {
        switch(typeBomb) {
            case AROUND -> {
                return controller.getNbAroundBomb();
            }
            case ROW -> {
                return controller.getNbRowBomb();
            }
            case COLUMN -> {
                return controller.getNbColumnBomb();
            }
            case LARGE -> {
                return controller.getNbLargeBomb();
            }
        }
        return 0;
    }

    public void updateInterface() {
        Label nbLife = controller.getNbLife();
        Label stage = controller.getStage();
        Label score = controller.getScore();
        Player player = controller.getPlayer();
        nbLife.setText(String.valueOf(player.getHealth()));
        stage.setText(String.valueOf(controller.getStageNumber()));
        int nbKill = controller.getNbKill();
        int bestNbKill = controller.getBestNbKill();
        score.setText(String.valueOf(nbKill*100));
        if(nbKill>bestNbKill) controller.setBestNbKill(nbKill);
        controller.getBestScore().setText(String.valueOf(bestNbKill*100));
    }


}

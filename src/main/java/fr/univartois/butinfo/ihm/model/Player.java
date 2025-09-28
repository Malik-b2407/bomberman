package fr.univartois.butinfo.ihm.model;
/**
 * Ce logiciel est distribué à des fins éducatives.
 *
 * Il est fourni "tel quel", sans garantie d'aucune sorte, explicite
 * ou implicite, notamment sans garantie de qualité marchande, d'adéquation
 * à un usage particulier et d'absence de contrefaçon.
 * En aucun cas, les auteurs ou titulaires du droit d'auteur ne seront
 * responsables de tout dommage, réclamation ou autre responsabilité, que ce
 * soit dans le cadre d'un contrat, d'un délit ou autre, en provenance de,
 * consécutif à ou en relation avec le logiciel ou son utilisation, ou avec
 * d'autres éléments du logiciel.
 *
 * (c) 2022-2025 Romain Wallon - Université d'Artois.
 * Tous droits réservés.
 */

import fr.univartois.butinfo.ihm.controller.BombermanController;

import java.util.Random;

/**
 * la classe Player représente le personnage du joueur qui utilise l'application.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public class Player extends AbstractCharacter {

    private final BombermanController controller;
    private static final Random rand = new Random();

    /**
     * Construit un nouveau Player.
     */
    public Player(BombermanController controller) {
        super(3, controller);
        this.controller = controller;
        resetPosition();
        launchMonitor();
    }

    public void launchMonitor() {
        monitorPosition(this::checkPosition, this::isDead);
    }

    private void isDead() {
        decHealth();

        controller.stopInputs(5).thenRun(() -> {
            if(getHealth()<=0) return;
            controller.onClickButtonReset();
            launchMonitor();
        });
    }

    private void isOnChest(Tile tile) {
        tile.setContent(TileContent.LAWN);
        int value = rand.nextInt(10);
        switch(value) {
            case 1, 2, 3 -> {
                controller.useBomb(TypeBomb.ROW, true);
                controller.setSubTitle("+1 Row Bomb");
            }
            case 4, 5, 6 -> {
                controller.useBomb(TypeBomb.COLUMN, true);
                controller.setSubTitle("+1 Column Bomb");
            }
            case 7 -> {
                controller.useBomb(TypeBomb.LARGE, true);
                controller.setSubTitle("+1 Large Bomb");
            }
            case 8 -> {
                controller.getPlayer().incHealth();
                controller.setSubTitle("+1 Vie");
            }
            default -> controller.setSubTitle("Coffre Vide...");
        }
    }


    public void resetPosition() {
        setPosition(1,1);
    }

    private boolean checkPosition() {
        Tile tile = getObjectMap().get(getRow(),getColumn());
        if (tile.getContent().equals(TileContent.EXPLOSION) || isAnEnemy(tile.getContent())) {
            controller.playerIsDead();
            return true;
        }

        // hors context \\
        Tile gameTile = controller.getGameMap().get(getRow(),getColumn());
        if (gameTile.getContent() == TileContent.CHEST) {
            isOnChest(gameTile);
        }
        // hors context \\

        return false;
    }

    /*
     * (non-Javadoc)
     *
     * @see fr.univartois.butinfo.ihm.bomberman.model.AbstractCharacter#getName()
     */
    @Override
    public String getName() {
        return "agent";
    }

}

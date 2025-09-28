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
import javafx.animation.AnimationTimer;

import java.util.function.BooleanSupplier;

/**
 * La classe AbstractCharacter est la classe parente des différents personnages pouvant se
 * déplacer dans le jeu du Bomberman.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public abstract class AbstractCharacter {

    /**
     * La ligne où se trouve ce personnage.
     */
    private int row;

    /**
     * La colonne où se trouve ce personnage.
     */
    private int column;

    /**
     * Les points de vie restants pour ce personnage.
     */
    private int health;

    private BombermanController controller;
    private GameMap objectMap;
    private AnimationTimer timer;

    /**
     * Crée une nouvelle instace de AbstractCharacter.
     *
     * @param initialHealth Les points de vie initiaux du personnage.
     */
    protected AbstractCharacter(int initialHealth, BombermanController controller) {
        this.health = initialHealth;
        this.controller=controller;
        this.objectMap=controller.getObjectMap();
    }

    public void setController(BombermanController controller) {
        this.health=getInitialHealth();
        this.controller = controller;
        this.objectMap=controller.getObjectMap();
    }

    /**
     * Donne le nom de ce personnage.
     *
     * @return Le nom de ce personnage.
     */
    public abstract String getName();

    /**
     * Donne la ligne où se trouve ce personnage.
     *
     * @return La ligne où se trouve ce personnage.
     */
    public int getRow() {
        return row;
    }

    /**
     * Donne la colonne où se trouve ce personnage.
     *
     * @return La colonne où se trouve ce personnage.
     */
    public int getColumn() {
        return column;
    }

    public GameMap getObjectMap() {
        return objectMap;
    }

    /**
     * Modifie la position de ce personnage.
     *
     * @param row La ligne où se trouve maintenant ce personnage.
     * @param column La colonne où se trouve maintenant ce personnage.
     */
    public void setPosition(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public void monitorPosition(BooleanSupplier cond, Runnable exec) {
        timer = new AnimationTimer() {
            @Override
            public void handle(long l) {
                if (cond.getAsBoolean()) {
                    exec.run();
                    stop();
                }
            }
        };
        timer.start();
    }

    public void stopMonitorPosition() {
        timer.stop();
    }

    public static boolean isAnEnemy(TileContent tileContent) {
        switch (tileContent) {
            case GOBLIN, MINOTAUR, ROURKE, PUNKER, AGENT -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    /**
     * Donne les points de vie restants pour ce personnage.
     *
     * @return Les points de vie restants pour ce personnage.
     */
    public int getHealth() {
        return health;
    }
    public int getInitialHealth() {return 3;}

    /**
     * Augmente les points de vie de ce personnage.
     */
    public void incHealth() {
        health++;
        controller.updateInterface();
    }

    /**
     * Diminue les points de vie de ce personnage.
     */
    public void decHealth() {
        health--;
    }

}

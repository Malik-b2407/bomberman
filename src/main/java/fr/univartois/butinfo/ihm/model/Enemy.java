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
import fr.univartois.butinfo.ihm.controller.Move;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * La classe Enemy représente un adversaire du joueur dans le jeu du Bomberman.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public class Enemy extends AbstractCharacter {

    private enum Direction {
        UP, DOWN, LEFT, RIGHT;
    }

    /**
     * Le nom de ce personnage.
     */
    private final String name;

    private static final Random rand = new Random();
    private final BombermanController controller;
    private final Move move;

    private Timeline timeline;

    /**
     * Construit un nouvel Enemy.
     *
     * @param name Le nom du personnage.
     */
    public Enemy(String name, BombermanController controller) {
        super(1, controller);
        this.name = name;
        this.controller=controller;
        this.move=controller.getPlayMove();
        monitorPosition(this::isDead, this::doWhenDie);
        launchAutomaticMove();
    }

    public boolean isDead() {
        try {
            if (controller.getObjectMap().get(getRow(), getColumn()).getContent() == TileContent.EXPLOSION) return true;
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    public void doWhenDie() {
        controller.getListEnemy().remove(this);
        stopAutomaticMove();
        stopMonitorPosition();
        controller.updateNbEnemies();
        controller.updateInterface();
    }

    public void launchAutomaticMove() {
        // Calculer le délai aléatoire en fonction du nom de l'ennemi
        double randomDelay;
        switch (name) {
            case "agent" -> randomDelay=0.25;
            case "minotaur" ->  randomDelay=0.5;
            case "rourke" ->  randomDelay=1d;
            case "punker" ->  randomDelay=1.5;
            default ->  randomDelay=2d;
        }
        // Ajouter un délai aléatoire pour chaque ennemi
        randomDelay += rand.nextDouble() * 0.5; // délai entre 0.5 et 2.5 secondes
        timeline = new Timeline(new KeyFrame(Duration.seconds(randomDelay), event -> automaticMove()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    public void stopAutomaticMove() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
    }
    
    private void automaticMove() {
        int i = getRow();
        int j = getColumn();
        Tile currentTile = controller.getObjectMap().get(i, j);
        
        // Vérifier que l'ennemi est bien sur la tuile
        if (currentTile==null || !isAnEnemy(currentTile.getContent())) {
            stopAutomaticMove();
            return;
        }

        // Liste des directions possibles
        List<Direction> possibleMoves = new ArrayList<>();
        
        // Vérifier chaque direction en tenant compte des autres ennemis
        if (move.allowMove(i+1, j, this)) possibleMoves.add(Direction.RIGHT);
        if (move.allowMove(i-1, j, this)) possibleMoves.add(Direction.LEFT);
        if (move.allowMove(i, j+1, this)) possibleMoves.add(Direction.DOWN);
        if (move.allowMove(i, j-1, this)) possibleMoves.add(Direction.UP);
        
        // Si aucun mouvement possible, ne rien faire
        if (possibleMoves.isEmpty()) return;
        
        // Choisir une direction aléatoire
        Direction chosenDirection = possibleMoves.get(rand.nextInt(possibleMoves.size()));

        // Effectuer le mouvement
        switch (chosenDirection) {
            case RIGHT -> move.moveRight(currentTile, this);
            case LEFT -> move.moveLeft(currentTile, this);
            case DOWN -> move.moveDown(currentTile, this);
            case UP -> move.moveUp(currentTile, this);
        }
    }





    /*
     * (non-Javadoc)
     *
     * @see fr.univartois.butinfo.ihm.bomberman.model.AbstractCharacter#getName()
     */
    @Override
    public String getName() {
        return name;
    }

}
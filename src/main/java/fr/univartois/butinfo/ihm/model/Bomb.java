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
import javafx.animation.PauseTransition;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * La classe Bomb représente une bombe qui peut être déposée sur une tuile de la map afin
 * de faire exploser le contenu des tuiles environnantes.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public class Bomb {

    /**
     * La carte du jeu avec laquelle la bombe va intéragir.
     */
    protected GameMap gameMap;
    /**
     * La carte du jeu où cette bombe a été déposée.
     */
    protected GameMap objectMap;

    protected BombermanController controller;

    /**
     * La ligne de la carte où cette bombe a été déposée.
     */
    protected int row;

    /**
     * La colonne de la carte où cette bombe a été déposée.
     */
    protected int column;

    private static final int[][] AROUND_OFFSETS = {
            {0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}
    };

    private static final int[][] ROW_OFFSETS = {
            {0, 0}, {1, 0}, {-1, 0}
    };

    private static final int[][] COLUMN_OFFSETS = {
            {0, 0}, {0, 1}, {0, -1}
    };

    protected TypeBomb typeBomb;

    /**
     * Constructeur par défaut.
     */
    private Bomb( BombermanController controller, GameMap gameMap, GameMap objectMap, Player player, TypeBomb typeBomb) {
        this.controller=controller;
        this.gameMap = gameMap;
        this.objectMap = objectMap;
        this.typeBomb=typeBomb;
        controller.useBomb(typeBomb, false);
        setPosition(player);
    }

    public Bomb(BombermanController controller) {
        this(controller , controller.getGameMap(), controller.getObjectMap(), controller.getPlayer(), controller.getBombSelected());
    }

    /**
     * Modifie la position où cette bombe a été déposée.
     *
     * @param row La ligne de la carte où cette bombe a été déposée.
     * @param column La colonne de la carte où cette bombe a été déposée.
     */
    private void setPosition(int row, int column) {
        this.row = row;
        this.column = column;
        explode(); // doit être exécuté aprés setPosition car on peut avoir besoin de la position pour exploser
    }

    private void setPosition(Player player) {
        setPosition(player.getRow(), player.getColumn());
    }


    /**
     * Donne le nom de cette bombe.
     *
     * @return Le nom de cette bombe.
     */
    public String getName() {
        return typeBomb.name();
    }

    private void explode() {
        switch (typeBomb) {
            case ROW -> explodeRow();
            case COLUMN -> explodeColumn();
            case LARGE -> explodeLarge();
            default -> explodeAround();
        }
    }

    private void explodeRow() {
        explode(this::objectMapSetRow, this::gameMapExplodeRow);
    }

    private void explodeColumn() {
        explode(this::objectMapSetColumn, this::gameMapExplodeColumn);
    }

    private void explodeLarge() {
        explode(this::objectMapSetLarge, this::gameMapExplodeLarge);
    }

    private void explodeAround() {
        explode(this::objectMapSetAround, this::gameMapExplodeAround);
    }

    private void explode(Consumer<TileContent> setEnv, Runnable explodeMap) {
        objectMap.get(this.row, this.column).setContent(contentByType());
        PauseTransition pause = new PauseTransition(javafx.util.Duration.seconds(getDelay()));
        pause.setOnFinished( event -> {
            setEnv.accept(TileContent.EXPLOSION);
            if(typeBomb==TypeBomb.AROUND) controller.useBomb(typeBomb,true);
            PauseTransition pause2 = new PauseTransition(javafx.util.Duration.seconds(getDelayExplosion()));
            pause2.setOnFinished(event2 -> {
                explodeMap.run();
                setEnv.accept(TileContent.EMPTY);
            });
            pause2.play();
        });
        pause.play();
    }

    // New methods after factorizing
    private void applyOffsets(int[][] offsets, BiConsumer<Integer, Integer> action) {
        for (int[] offset : offsets) {
            int r = this.row + offset[0];
            int c = this.column + offset[1];
            action.accept(r, c);
        }
    }
    private void objectMapSetAround(TileContent tileContent) {
        applyOffsets(AROUND_OFFSETS, (r, c) -> objectMap.get(r, c).setContent(tileContent));
    }
    private void gameMapExplodeAround() {
        applyOffsets(AROUND_OFFSETS, (r, c) -> gameMap.explode(r, c));
    }
    private void objectMapSetRow(TileContent tileContent) {
        applyOffsets(ROW_OFFSETS, (r, c) -> objectMap.get(r, c).setContent(tileContent));

        try {
            if (explodeThrough(this.row + 1, this.column))
                objectMap.get(this.row + 2, this.column).setContent(tileContent);
            if (explodeThrough(this.row - 1, this.column))
                objectMap.get(this.row - 2, this.column).setContent(tileContent);
        } catch (Exception e) {
            // Sorti de la carte
        }
    }
    private void gameMapExplodeRow() {
        applyOffsets(ROW_OFFSETS, (r, c) -> gameMap.explode(r, c));
        try {
            if (explodeThrough(this.row + 1, this.column))
                gameMap.explode(this.row + 2, this.column);
            if (explodeThrough(this.row - 1, this.column))
                gameMap.explode(this.row - 2, this.column);
        } catch (Exception e) {
            // Sorti de la carte
        }
    }
    private void objectMapSetColumn(TileContent tileContent) {
        applyOffsets(COLUMN_OFFSETS, (r, c) -> objectMap.get(r, c).setContent(tileContent));

        try {
            if (explodeThrough(this.row, this.column + 1))
                objectMap.get(this.row, this.column + 2).setContent(tileContent);
            if (explodeThrough(this.row, this.column - 1))
                objectMap.get(this.row, this.column - 2).setContent(tileContent);
        } catch (Exception e) {
            // Sorti de la carte
        }
    }
    private void gameMapExplodeColumn() {
        applyOffsets(COLUMN_OFFSETS, (r, c) -> gameMap.explode(r, c));

        try {
            if (explodeThrough(this.row, this.column + 1))
                gameMap.explode(this.row, this.column + 2);
            if (explodeThrough(this.row, this.column - 1))
                gameMap.explode(this.row, this.column - 2);
        } catch (Exception e) {
            // Sorti de la carte
        }
    }
    private void objectMapSetLarge(TileContent tileContent) {
        objectMapSetAround(tileContent); // Réutilise la méthode autour

        try {
            if (explodeThrough(this.row + 1, this.column))
                objectMap.get(this.row + 2, this.column).setContent(tileContent);
            if (explodeThrough(this.row - 1, this.column))
                objectMap.get(this.row - 2, this.column).setContent(tileContent);
            if (explodeThrough(this.row, this.column + 1))
                objectMap.get(this.row, this.column + 2).setContent(tileContent);
            if (explodeThrough(this.row, this.column - 1))
                objectMap.get(this.row, this.column - 2).setContent(tileContent);
        } catch (Exception e) {
            // Sorti de la carte
        }
    }
    private void gameMapExplodeLarge() {
        gameMapExplodeAround(); // Explose au centre et à ±1

        try {
            if (explodeThrough(this.row + 1, this.column))
                gameMap.explode(this.row + 2, this.column);
            if (explodeThrough(this.row - 1, this.column))
                gameMap.explode(this.row - 2, this.column);
            if (explodeThrough(this.row, this.column + 1))
                gameMap.explode(this.row, this.column + 2);
            if (explodeThrough(this.row, this.column - 1))
                gameMap.explode(this.row, this.column - 2);
        } catch (Exception e) {
            // Sorti de la carte
        }
    }

    private boolean explodeThrough(int i, int j) {
        TileContent content = gameMap.get(i, j).getContent();
        return content != TileContent.BRICK_WALL && content != TileContent.SOLID_WALL;
    }

    private TileContent contentByType() {
        switch (typeBomb) {
            case ROW -> {
                return TileContent.ROW_BOMB;
            }
            case COLUMN -> {
                return TileContent.COLUMN_BOMB;
            }
            case LARGE -> {
                return TileContent.LARGE_BOMB;
            }
            default -> {
                return TileContent.BOMB;
            }
        }
    }

    /**
     * Donne le délai entre le moment où cette bombe est posée et le moment où elle
     * explose (en secondes).
     *
     * @return Le délai avant l'explosion de cette bombe.
     */
    public int getDelay() {
        return 2;
    }
    public int getDelayExplosion() {
        return 1;
    }

    /*
     * (non-Javadoc)
     *
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return getName();
    }

}

package fr.univartois.butinfo.ihm.model;

import fr.univartois.butinfo.ihm.controller.BombermanController;
import javafx.beans.binding.Bindings;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.util.NoSuchElementException;
import java.util.Random;

import static fr.univartois.butinfo.ihm.controller.BombermanController.getCellSize;

public class GameMapFactory {
    private static final Random rand = new Random();
    private static BombermanController controller;
    private GameMapFactory() {
    }

    public static void setController(BombermanController controller) {
        GameMapFactory.controller = controller;
    }

    public static void resetMap(GameMap map) {
        for (int i = 0; i < map.getHeight(); i++) {
            for (int j = 0; j < map.getWidth(); j++) {
                map.get(i, j).setContent(tileContent(i, j, map));
            }
        }
    }

    public static GameMap createMap(int height, int width, GridPane gridPane) {
        GameMap map = createEmptyMap(height, width, gridPane);
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                map.get(i, j).setContent(tileContent(i, j, map));
            }
        }
        return map;
    }

    public static GameMap createEmptyMap(int height, int width, GridPane gridPane) {
        GameMap map = new GameMap(height, width, controller);
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                Tile tile = map.get(i, j);
                tile.setContent(TileContent.EMPTY);

                ImageView imageView = new ImageView();
                imageView.setFitWidth(getCellSize());
                imageView.setFitHeight(getCellSize());

                // Création de la liaison de données entre l'image et le contenu de la tuile
                imageView.imageProperty().bind(
                        Bindings.createObjectBinding(
                                () -> loadImage(tile.getContent().getName()),
                                tile.getContentProperty()
                        )
                );

                gridPane.add(imageView, i, j);
            }
        }
        return map;
    }

    private static TileContent tileContent(int i, int j, GameMap map) {
        // Initialisation du contenu de la tuile en fonction de sa position
        if (i == 0 || i == map.getHeight() - 1 || j == 0 || j == map.getWidth() - 1) { // contour en solid_wall
            return TileContent.SOLID_WALL;
        } else if ((i % 2 == 0 && j % 2 == 0)) { // créer un quadrillage |-|_|-|_|
            return TileContent.SOLID_WALL;
        } else if ( (i == 1 && (j == 1 || j == 2)) || (i == 2 && j == 1) ) { // case initial et autour -> lawn
            return TileContent.LAWN;
        } else {
            boolean rand1 = rand.nextBoolean();
            boolean rand2 = rand.nextBoolean();
            if(rand1 && rand2) {
                return TileContent.BRICK_WALL; // 1/4 chances
            } else {
                return TileContent.LAWN;
            }
        }
    }

    public static void initEnemies(BombermanController controller) {
        controller.getListEnemy().clear();
        GameMap gameMap = controller.getGameMap();
        GameMap objectMap = controller.getObjectMap();
        for (int i = 0; i < objectMap.getHeight(); i++) {
            for (int j = 0; j < objectMap.getWidth(); j++) {
                if (gameMap.get(i, j).getContent().isEmpty()) {
                    if ( i < 4 && j < 4 ) continue; // empêche spawn kill
                    if (randomBooleanPercent(15)) {
                        TileContent content = randomEnemy();
                        Enemy enemy = new Enemy(content.getName(), controller);
                        enemy.setPosition(i, j);
                        objectMap.get(i, j).setContent(content);
                        controller.getListEnemy().add(enemy);
                    }
                }
            }
        }
        gameMap.get(gameMap.getHeight()-2, gameMap.getWidth()-2).setContent(TileContent.LAWN);
        Enemy enemy = new Enemy("goblin", controller);
        enemy.setPosition(gameMap.getHeight()-2, gameMap.getWidth()-2);
        objectMap.get(gameMap.getHeight()-2, gameMap.getWidth()-2).setContent(TileContent.GOBLIN);
        controller.getListEnemy().add(enemy);
    }

    private static boolean randomBooleanPercent(int n) {
        return rand.nextInt(100) < n;
    }

    private static TileContent randomEnemy() {
        if (randomBooleanPercent(4)) {
            return TileContent.AGENT;
        } else if (randomBooleanPercent(8)) {
            return TileContent.MINOTAUR;
        } else if (randomBooleanPercent(20)) {
            return TileContent.ROURKE;
        } else if (randomBooleanPercent(40)) {
            return TileContent.PUNKER;
        } else {
            return TileContent.GOBLIN;
        }
    }

    public static void setEmptyMap(GameMap map) {
        for (int i = 0; i < map.getHeight(); i++) {
            for (int j = 0; j < map.getWidth(); j++) {
                map.get(i, j).setContent(TileContent.EMPTY);
            }
        }
    }

    private static Image loadImage(String imageName) {
        try {
            // Ajouter l'extension .png si elle n'est pas présente
            if (!imageName.endsWith(".png")) {
                imageName = imageName + ".png";
            }

            URL url = GameMapFactory.class.getResource("/fr/univartois/butinfo/ihm/image/" + imageName);
            if (url == null) {
                throw new NoSuchElementException("Image non trouvée : " + imageName);
            }
            return new Image(url.toExternalForm(), getCellSize(), getCellSize(), true, true);
        } catch (NullPointerException | IllegalArgumentException e) {
            throw new NoSuchElementException("Impossible de charger l'image : " + imageName, e);
        }
    }
}

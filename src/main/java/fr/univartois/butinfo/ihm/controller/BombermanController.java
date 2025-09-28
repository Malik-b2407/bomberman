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

package fr.univartois.butinfo.ihm.controller;

import fr.univartois.butinfo.ihm.model.*;
import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;


/**
 * La classe HelloController illustre le fonctionnement du contrôleur associé à une vue.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public class BombermanController {

    private static final int CELL_SIZE=48;
    private static final int INIT_MAP_WIDTH = 5;
    private static final int INIT_MAP_HEIGHT = 5;
    private int mapWidth=INIT_MAP_WIDTH;
    private int mapHeight=INIT_MAP_HEIGHT;

    private GameMap gameMap;
    private GameMap objectMap;
    private GameMap playMap;

    private Move playMove;

    private Player player;

    private InventoryController inventoryController;

    private final Facade facade = new Facade(this);

    private TypeBomb bombSelected;
    private int nbAroundBomb =0;
    private int nbRowBomb =0;
    private int nbColumnBomb =0;
    private int nbLargeBomb =0;

    private List<Enemy> listEnemy;
    private int nbEnemies;
    private int nbKill=0;
    private int bestNbKill=0;

    private Scene scene;
    private Pane inputBlocker;
    private EventHandler<KeyEvent> keyBlocker;

    private int stageNumber=0;

    /**
     * Le label de l'application, où l'on va pouvoir afficher des messages.
     * Cet attribut sera initialisé automatiquement par JavaFX grâce à l'annotation {@link FXML}.
     */
    @FXML
    private StackPane root;

    @FXML
    private Label subTitle;

    @FXML
    private Label nbLife;

    @FXML
    private Label stage;

    @FXML
    private Label score;

    @FXML
    private Label bestScore;

    @FXML
    private GridPane gridIndZero;

    @FXML
    private GridPane gridIndOne;

    @FXML
    private GridPane gridIndTwo;

    @FXML
    private void initialize() {
        stageNumber++;

        // init game map for map
        GameMapFactory.setController(this);
        gameMap = GameMapFactory.createMap(mapHeight, mapWidth,gridIndZero);

        // init game map for objects
        objectMap = GameMapFactory.createEmptyMap(mapHeight, mapWidth,gridIndOne);

        // init player
        player = new Player(this);

        // init game map for player
        playMap = GameMapFactory.createEmptyMap(mapHeight, mapWidth,gridIndTwo);
        playMap.get(1,1).setContent(TileContent.PLAYER);

        // Init class move
        playMove = new Move(playMap, gameMap, objectMap);

        // Init enemies
        listEnemy = new ArrayList<>();
        GameMapFactory.initEnemies(this);
        nbEnemies = listEnemy.size();
        updateNbEnemies();

        // Init type bomb
        bombSelected = TypeBomb.AROUND; // par défaut
        nbAroundBomb = 3;
        nbRowBomb = replaceValueIfInf(nbRowBomb, 2);
        nbColumnBomb = replaceValueIfInf(nbColumnBomb,2);
        nbLargeBomb = replaceValueIfInf(nbLargeBomb,1);

        facade.launchMonitorGame();
        updateInterface();

    }

    private int replaceValueIfInf(Integer value, int replaceBy) {
        if(value<replaceBy) return replaceBy;
        return value;
    }

    public void nextLevel() {
        reloadGame(mapWidth+2, mapHeight+2);
    }

    public void loseLevel() {
        stageNumber=0;
        nbKill=0;
        reloadGame(INIT_MAP_WIDTH, INIT_MAP_HEIGHT);
    }

    private void reloadGame(int mapWidth, int mapHeight) {
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        // Arrêter surveillance jeu
        facade.stopMonitorGame();
        // Nettoyer joueur
        player.stopMonitorPosition();
        // Nettoyer enemies
        stopEnemies();
        listEnemy.clear();
        // Nettoyer les grilles visuelles
        gridIndZero.getChildren().clear();
        gridIndOne.getChildren().clear();
        gridIndTwo.getChildren().clear();

        initialize();
        try {
            defreezeInputs();
            inventoryController.updateInventory();
        } catch(Exception e) {
            // ignore
        }

    }


    /**
     * Cette méthode exécute une action lorsque l'utilisateur clique sur le bouton de la fenêtre.
     * Le lien avec le bouton de l'application sera réalisé automatiquement par JavaFX grâce à
     * l'annotation {@link FXML}.
     */

    @FXML
    public void onClickButtonReset() {

        // Replace le joueur en haut à gauche
        playMap.getPlayerTile(player).setContent(TileContent.EMPTY);
        playMap.get(1, 1).setContent(TileContent.PLAYER);
        player.resetPosition();

        // Stoppe les ennemis existants
        stopEnemies();


        // Remet à zéro la carte avec une nouvelle disposition
        GameMapFactory.resetMap(gameMap);

        // Réinitialise les objets (bombes, bonus, etc.)
        GameMapFactory.setEmptyMap(objectMap);

        // Génère de nouveaux ennemis aléatoires
        GameMapFactory.initEnemies(this);

        // Réinitialise le texte affiché
        subTitle.setText("");
        updateInterface();
    }

    @FXML
    private void onClickInventory() {
        try {
            FXMLLoader invLoader = new FXMLLoader(getClass().getResource("/fr/univartois/butinfo/ihm/view/inventory.fxml"));

            // Définir manuellement le contrôleur AVANT le load()
            inventoryController = new InventoryController(this);
            invLoader.setController(inventoryController);

            Parent invView = invLoader.load();
            Scene invScene = new Scene(invView, 200, 400);

            Stage invStage = new Stage();
            invStage.setTitle("Inventaire");
            invStage.setScene(invScene);
            invStage.show();

            inventoryController.updateInventory();
        } catch(Exception ignored) {
            // Ignore
        }
    }

    @FXML
    public void onClickAroundBomb() {
        bombSelected=TypeBomb.AROUND;
        facade.putBomb();
    }
    @FXML
    public void onClickRowBomb() {
        bombSelected=TypeBomb.ROW;
        facade.putBomb();
    }
    @FXML
    public void onClickColumnBomb() {
        bombSelected=TypeBomb.COLUMN;
        facade.putBomb();
    }
    @FXML
    public void onClickLargeBomb() {
        bombSelected=TypeBomb.LARGE;
        facade.putBomb();
    }

    public void handleKeyPressed(KeyEvent keyEvent) {
        KeyCode key = keyEvent.getCode();
        Tile playerTile = playMap.getPlayerTile(player);
        switch (key) {
            case UP, W, Z -> {
                System.out.println("UP");
                // On met à jour la position du joueur dans la carte
                playMove.moveUp(playerTile, player);
            }
            case DOWN, S -> {
                System.out.println("DOWN");
                playMove.moveDown(playerTile, player);
            }
            case LEFT, A, Q -> {
                System.out.println("LEFT");
                playMove.moveLeft(playerTile, player);
            }
            case RIGHT, D -> {
                System.out.println("RIGHT");
                playMove.moveRight(playerTile, player);
            }
            case E -> {
                System.out.println("BOMB");
                facade.putBomb();
            }
            case SPACE -> onClickInventory();
            case DIGIT1 -> onClickAroundBomb();
            case DIGIT2 -> onClickRowBomb();
            case DIGIT3 -> onClickColumnBomb();
            case DIGIT4 -> onClickLargeBomb();
            case ESCAPE, ALT, TAB -> {
                // ignore
            }
            default -> {
                System.out.println("Touche Inconnu");
                facade.setSubTitle("Touche Inconnu, veuillez lire le fichier README.md pour connaître les contrôles.");
            }
        }
        try {
            inventoryController.updateInventory();
        } catch(Exception e) {
            // ignore
        }
    }

    public void setSubTitle(String s) {
        facade.setSubTitle(s);
    }

    public CompletableFuture<Void>  stopInputs(int seconds) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        freezeInputs();
        PauseTransition pause = new PauseTransition(Duration.seconds(seconds));
        pause.setOnFinished(e -> {
            defreezeInputs();
            future.complete(null);
        });
        pause.play();

        return future;
    }

    private void freezeInputs() {

        // --- Bloque la souris ---
        inputBlocker = new Pane();
        inputBlocker.setPickOnBounds(true);
        inputBlocker.setStyle("-fx-background-color: transparent;");
        inputBlocker.setPrefSize(root.getWidth(), root.getHeight());

        // Redimensionne si nécessaire
        root.widthProperty().addListener((obs, oldVal, newVal) -> inputBlocker.setPrefWidth(newVal.doubleValue()));
        root.heightProperty().addListener((obs, oldVal, newVal) -> inputBlocker.setPrefHeight(newVal.doubleValue()));

        root.getChildren().add(inputBlocker);

        // --- Bloque le clavier ---
        keyBlocker = KeyEvent::consume; // empêche toute action clavier
        scene.addEventFilter(KeyEvent.KEY_PRESSED, keyBlocker);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, keyBlocker);

    }

    private void defreezeInputs() {
        root.getChildren().remove(inputBlocker);
        scene.removeEventFilter(KeyEvent.KEY_PRESSED, keyBlocker);
        scene.removeEventFilter(KeyEvent.KEY_RELEASED, keyBlocker);}

    public void updateInterface() {
        facade.updateInterface();
    }

    public void gameOver() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Vous avez épuisée toutes vos vie", ButtonType.OK);
            alert.setHeaderText("Game Over");
            alert.showAndWait();
        });
        loseLevel();
    }

    private void stopEnemies() {
        for (Enemy enemy : listEnemy) {
            enemy.stopAutomaticMove();
        }
        listEnemy.clear();
    }

    public void updateNbEnemies() {
        int nbKillNow=0;
        if(nbEnemies > listEnemy.size()) nbKillNow=nbEnemies-listEnemy.size();
        for(int i = 0; i < nbKillNow; i++) {
            incNbKill();
            if(i>=2) {
                incNbKill();
            }
        }
        if(nbKillNow>=2) {
            if(nbKillNow==2) setSubTitle("Double kill ! Bonus de 100 points");
            else setSubTitle("Multiple Kill ! Bonus de "+ (nbKillNow * 100) +" points");
        }
        setNbEnemies(listEnemy.size());
    }

    public void incNbKill() {
        nbKill++;
        updateInterface();
    }

    public void useBomb(TypeBomb typeBomb, boolean increase) {
        int value;
        if(increase) value=1;
        else value=-1;
        switch(typeBomb) {
            case AROUND -> nbAroundBomb+=value;
            case ROW -> nbRowBomb+=value;
            case COLUMN -> nbColumnBomb+=value;
            case LARGE -> nbLargeBomb+=value;
        }
        try {
            inventoryController.updateInventory();
        } catch(Exception e) {
            // ignore
        }
    }


    public void playerIsDead() {
        setSubTitle("Vous êtes mort par "+getObjectMap().get(player.getRow(),player.getColumn()).getContent().getName());
    }

    public void setScene(Scene scene) {
        this.scene = scene;
    }

    public void setBestNbKill(int bestNbKill) {
        if (bestNbKill<0) throw new IllegalArgumentException("Error : value cannot be inf to zero");
        this.bestNbKill = bestNbKill;
    }

    public void setNbEnemies(int nbEnemies) {
        if (bestNbKill<0) throw new IllegalArgumentException("Error : value cannot be inf to zero");
        this.nbEnemies = nbEnemies;
    }

    public Label getNbLife() {
        return nbLife;
    }

    public int getStageNumber() {
        return stageNumber;
    }

    public Label getStage() {
        return stage;
    }

    public int getNbKill() {
        return nbKill;
    }

    public int getBestNbKill() {
        return bestNbKill;
    }

    public Label getScore() {
        return score;
    }

    public Label getBestScore() {
        return bestScore;
    }

    public int getNbEnemies() {
        return nbEnemies;
    }

    public Label getSubTitle() {
        return subTitle;
    }

    public static int getCellSize() {
        return CELL_SIZE;
    }

    public GameMap getObjectMap() {
        return objectMap;
    }

    public GameMap getGameMap() {
        return gameMap;
    }

    public Move getPlayMove() {
        return playMove;
    }

    public Player getPlayer() {
        return player;
    }

    public TypeBomb getBombSelected() {
        return bombSelected;
    }

    public List<Enemy> getListEnemy() {
        return listEnemy;
    }

    public int getNbAroundBomb() {
        return nbAroundBomb;
    }

    public int getNbRowBomb() {
        return nbRowBomb;
    }

    public int getNbColumnBomb() {
        return nbColumnBomb;
    }

    public int getNbLargeBomb() {
        return nbLargeBomb;
    }


}

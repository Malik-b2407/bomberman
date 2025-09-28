package fr.univartois.butinfo.ihm.model;

import fr.univartois.butinfo.ihm.controller.BombermanController;

public class GameMap {

    private final Tile[][] tiles;
    private final int height;
    private final int width;
    private final BombermanController controller;

    public GameMap(int height, int width, BombermanController controller) {
        this.tiles = new Tile[height][width];
        this.height=height;
        this.width=width;
        this.controller=controller;
        init();
    }

    private void init() {
        for(int i = 0; i < height; i++) {
            for(int j = 0; j < width; j++) {
                tiles[i][j] = new Tile(i,j,controller);
            }
        }
    }

    public Tile get(int i, int j) {
        if (isOutOfBound(i, j)) return null;
        return tiles[i][j];
    }

    public Tile getPlayerTile(Player player) {
        return tiles[player.getRow()][player.getColumn()];
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public void explode(int i, int j) {
        if (isOutOfBound(i, j)) return;
        tiles[i][j].monitorTile();
    }

    @SuppressWarnings("Method are always inverted")
    public boolean isOutOfBound(int i, int j) {
        return i < 0 || i >= height || j < 0 || j >= width;
    }

    public boolean isEmpty() {
        return tiles[0][0].getContent().isEmpty();
    }
}

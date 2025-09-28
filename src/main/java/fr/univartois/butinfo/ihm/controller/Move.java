package fr.univartois.butinfo.ihm.controller;

import fr.univartois.butinfo.ihm.model.*;

public class Move {
    private final GameMap playMap;
    private final GameMap gameMap;
    private final GameMap objectMap;

    public Move(GameMap playMap, GameMap gameMap, GameMap objectMap) {
        this.playMap = playMap;
        this.gameMap = gameMap;
        this.objectMap = objectMap;
    }

    public void moveUp(Tile charTile, AbstractCharacter character) {
        int x = charTile.getRow();
        int y = charTile.getColumn()-1;
        if (!allowMove(x, y, character)) return;
        character.setPosition(x, y);
        updateMap(x, y, charTile, character);
    }

    public void moveDown(Tile charTile, AbstractCharacter character) {
        int x = charTile.getRow();
        int y = charTile.getColumn()+1;
        if (!allowMove(x, y, character)) return;
        character.setPosition(x, y);
        updateMap(x, y, charTile, character);
    }

    public void moveLeft(Tile charTile, AbstractCharacter character) {
        int x = charTile.getRow()-1;
        int y = charTile.getColumn();
        if (!allowMove(x, y, character)) return;
        character.setPosition(x, y);
        updateMap(x, y, charTile, character);
    }

    public void moveRight(Tile charTile, AbstractCharacter character) {
        int x = charTile.getRow()+1;
        int y = charTile.getColumn();
        if (!allowMove(x, y, character)) return;
        character.setPosition(x, y);
        updateMap(x, y, charTile, character);
    }

    private void updateMap(int x, int y, Tile charTile, AbstractCharacter character) {
        TileContent typeChar = charTile.getContent();
        charTile.setContent(TileContent.EMPTY);
        if (character instanceof Player) {
            playMap.get(x,y).setContent(typeChar);
        } else  {
            objectMap.get(x,y).setContent(typeChar);
        }
    }


    public boolean allowMove(int i, int j, AbstractCharacter character) {

        // Vérification des limites
        if (i < 0 || i >= gameMap.getHeight() || j < 0 || j >= gameMap.getWidth()) {
            return false;
        }
        
        // Vérification du contenu de la case cible
        TileContent targetContent = objectMap.get(i, j).getContent();
        
        // Si le personnage est un ennemi, empêcher la collision avec d'autres ennemis
        if (character instanceof Enemy) {
            return gameMap.get(i, j).isEmpty() && 
                   (targetContent == null || targetContent == TileContent.EMPTY);
        }
        
        // Pour les autres cas (joueur), comportement normal
        return gameMap.get(i, j).isEmpty() && objectMap.get(i, j).isEmpty();
    }
}
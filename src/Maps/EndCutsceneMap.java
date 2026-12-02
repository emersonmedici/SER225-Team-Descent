package Maps;

import Level.*;
import NPCs.Dave;
import Scripts.TestMap.EndCutsceneScript;
import Tilesets.CommonTileset;
import Utils.Point;
import java.util.ArrayList;

public class EndCutsceneMap extends Map {
    public EndCutsceneMap() {
        super("EndCutsceneMap.txt", new CommonTileset());
        this.playerStartPosition = getMapTile(20, 15).getLocation();
        this.ambientTrack = "chase.wav";
        this.showInventoryUI = false;
        this.musicFadeInSeconds = 0.5f;
    }

    @Override
    public ArrayList<EnhancedMapTile> loadEnhancedMapTiles() {
        return new ArrayList<>();
    }

    @Override
    public ArrayList<NPC> loadNPCs() {
        ArrayList<NPC> npcs = new ArrayList<>();
        Dave dave = new Dave(7, getMapTile(20, 18).getLocation());
        dave.setIsHidden(true); // appears later in the script!
        npcs.add(dave);
        return npcs;
    }

    @Override
    public ArrayList<Trigger> loadTriggers() {
        ArrayList<Trigger> triggers = new ArrayList<>();
        Point start = getMapTile(20, 15).getLocation();
        triggers.add(new Trigger(start.x, start.y, 100, 100, new EndCutsceneScript()));
        return triggers;
    }

    

}
package Maps;

import Level.Map;
import Level.NPC;
import NPCs.Car;
import Tilesets.CommonTileset;
import java.util.ArrayList;

// The credits backdrop: the prologue road at night, with the car driving off into the dark
public class CreditsMap extends Map {
    public CreditsMap() {
        super("ProlougeMap.txt", new CommonTileset());
    }

    @Override
    public ArrayList<NPC> loadNPCs() {
        ArrayList<NPC> npcs = new ArrayList<>();
        // starts where the car is parked in the prologue, waits 4 seconds (240 frames), then drives left
        npcs.add(new Car(1, getMapTile(15, 34).getLocation().subtractX(200), 2f, 2000, 240));
        return npcs;
    }
}
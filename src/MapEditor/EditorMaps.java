package MapEditor;

import Level.Map;
import Maps.ProlougeMap;
import Maps.TestMap;
import Maps.TitleScreenMap;
import Maps.Cutscene1Map;
import Maps.Level1Map;
import Maps.Level1NewMap;
import Maps.NothingMap;
import Maps.EndCutsceneMap;
import Maps.NewMapChase;

import java.util.ArrayList;

public class EditorMaps {
    public static ArrayList<String> getMapNames() {
        return new ArrayList<String>() {{
            add("TestMap");
            add("TitleScreen");
            add("ProlougeMap");
            add("Level1Map");
            add("Level1NewMap");
            add("Cutscene1Map");
            add("NothingMap");
            add("EndCutsceneMap");
            add("NewMapChase");
        }};
    }

    public static Map getMapByName(String mapName) {
        switch(mapName) {
            case "TestMap":
                return new TestMap();
            case "TitleScreen":
                return new TitleScreenMap();
            case "ProlougeMap":
                return new ProlougeMap();
            case "Level1Map":
                return new Level1Map();
            case "Level1NewMap":
                return new Level1NewMap();
            case "Cutscene1Map":
                return new Cutscene1Map();
            case "NothingMap":
                return new NothingMap();
            case "EndCutsceneMap":
                return new EndCutsceneMap();
            case "NewMapChase":
                return new NewMapChase();
            default:
                throw new RuntimeException("Unrecognized map name");
        }
    }
}

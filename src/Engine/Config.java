package Engine;

import Utils.Colors;
import java.awt.*;

/*
 * This class holds some constants like window width/height and resource folder locations
 * Tweak these as needed prior to running the application
 */
public class Config {
    public static final int TARGET_FPS = 60;
    public static final String RESOURCES_PATH = "";
    public static final String MAP_FILES_PATH = "MapFiles/";
    // music and sounds are loaded from inside the game (the Resources folder is a resource root), so they work in a jar too
    public static final String MUSIC_PATH = "Resources/Music/";
    public static final String SOUNDS_PATH = "Resources/Sounds/";
    public static final int GAME_WINDOW_WIDTH = 1920; //changed from 800 to 1920
    public static final int GAME_WINDOW_HEIGHT = 1080; //changed from 605 to 1080
    public static final Color TRANSPARENT_COLOR = Colors.MAGENTA;

    // POWER_SAVER does not hog CPU as much, but can potentially stutter/lag on lower end computers if they cannot handle reaching the target FPS
    // MAX_PERFORMANCE will have the game do whatever it takes to reach the target FPS, even if that means hogging the CPU
    public static final GameLoopType GAME_LOOP_TYPE = GameLoopType.POWER_SAVER;

    // prevents Config from being instantiated
    private Config() { }

    //GIT TEST
}

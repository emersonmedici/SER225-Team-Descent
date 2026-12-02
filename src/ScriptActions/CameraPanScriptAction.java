package ScriptActions;

import Level.ScriptState;

// Slides the camera up by a set distance (pixels) and leaves it there
public class CameraPanScriptAction extends ScriptAction {
    private final float distance, speed;
    private float moved;

    public CameraPanScriptAction(float distanceUp, float speed) {
        this.distance = distanceUp;
        this.speed = speed;
    }

    @Override
    public void setup() {
        moved = 0;
        map.setAdjustCamera(false); // otherwise the camera snaps back to Tyson every frame
    }

    @Override
    public ScriptState execute() {
        float step = Math.min(speed, distance - moved);
        map.getCamera().moveY(-step);
        moved += step;
        return moved >= distance ? ScriptState.COMPLETED : ScriptState.RUNNING;
    }
}
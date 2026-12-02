package ScriptActions;

import Level.ScriptState;
import Level.StepCounter;
import Utils.Direction;
import Level.StepCounter;
import Sound.SoundManager;

// Walks Tyson a set distance (in pixels), then leaves him standing
public class PlayerWalkScriptAction extends ScriptAction {
    private final StepCounter footsteps = new StepCounter(44);   
    private final Direction direction;
    private final float distance, speed;
    private float amountMoved;
    private Direction facing; // last left/right facing, so up/down walks don't flip his sprite

    public PlayerWalkScriptAction(Direction direction, float distance, float speed) {
        this.direction = direction;
        this.distance = distance;
        this.speed = speed;
    }

    @Override
    public void setup() {
        footsteps.reset();
        amountMoved = 0;
        facing = player.getFacingDirection();
    }

    @Override
    public ScriptState execute() {
        float step = Math.min(speed, distance - amountMoved);
        player.walk(direction, step);
        if (footsteps.addDistance(step)) {
            SoundManager.play(player.getFootstepSound(), speed > 3f ? 1f : 0.6f);
        }
        if (direction == Direction.UP || direction == Direction.DOWN) {
            player.setFacingDirection(facing);
        } else {
            facing = direction;
        }
        amountMoved += step;
        if (amountMoved >= distance) {
            player.stand(facing);
            return ScriptState.COMPLETED;
        }
        return ScriptState.RUNNING;
    }
}
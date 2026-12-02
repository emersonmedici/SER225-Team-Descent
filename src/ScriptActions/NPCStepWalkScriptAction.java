package ScriptActions;

import Level.ScriptState;
import Level.StepCounter;
import Sound.SoundEffect;
import Sound.SoundManager;
import Utils.Direction;

// Same as NPCWalkScriptAction, plus a footstep sound every stride
public class NPCStepWalkScriptAction extends NPCWalkScriptAction {
    private final SoundEffect sound;
    private final StepCounter footsteps;

    public NPCStepWalkScriptAction(int npcId, Direction direction, float distance, float speed,
                                   SoundEffect sound, float strideLength) {
        super(npcId, direction, distance, speed);
        this.sound = sound;
        this.footsteps = new StepCounter(strideLength);
    }

    @Override
    public ScriptState execute() {
        if (footsteps.addDistance(speed)) {
            // positional: louder and panned by where Dave is relative to Tyson
            SoundManager.playAt(sound, npc.getX() + npc.getWidth() / 2f,
                                       npc.getY() + npc.getHeight() / 2f);
        }
        return super.execute();
    }
}
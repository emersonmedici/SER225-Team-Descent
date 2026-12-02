package Scripts.TestMap;

import java.util.ArrayList;
import Level.GameListener;
import Level.Script;
import Level.ScriptState;
import ScriptActions.ScriptAction;
import Sound.SoundEffect;
import Sound.SoundManager;

// Walking up to the elevator in the level 2 room sends the player on to the next level.
public class EscapeScript extends Script {

    @Override
    public ArrayList<ScriptAction> loadScriptActions() {
        ArrayList<ScriptAction> actions = new ArrayList<>();
        actions.add(new ScriptAction() {
            @Override
            public ScriptState execute() {
                SoundManager.play(SoundEffect.DOOR_OPEN);
                for (GameListener listener : listeners) {
                    listener.onEnterFinalCutscene();
                }
                return ScriptState.COMPLETED;
            }
        });
        return actions;
    }
}
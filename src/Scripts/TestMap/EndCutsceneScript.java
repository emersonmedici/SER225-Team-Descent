package Scripts.TestMap;

import java.util.ArrayList;
import Level.Script;
import ScriptActions.*;
import Utils.Direction;
import Utils.Visibility;
import Level.GameListener;
import Level.ScriptState;
import Sound.SoundEffect;
import Sound.SoundManager;

public class EndCutsceneScript extends Script {

    private static final int DAVE_ID = 7;

    @Override
    public ArrayList<ScriptAction> loadScriptActions() {
        ArrayList<ScriptAction> a = new ArrayList<>();
        a.add(new LockPlayerScriptAction());
        //a.add(new WaitScriptAction(60));

        a.add(new ScriptAction() {
            @Override
            public ScriptState execute() {
                player.setFlashlightOn(false);
                return ScriptState.COMPLETED;
            }
        });

        // Tyson runs down about 9 tiles (48 pixels each)
        a.add(new PlayerWalkScriptAction(Direction.DOWN, 10 * 48, 5));

        // he stops, and Dave's first line plays
        a.add(new TextboxScriptAction() {{
            addText("Dave: TYSON!!!");
        }});

        // Dave's spot is above the top of the screen now, so he can appear unseen
        a.add(new NPCChangeVisibilityScriptAction(DAVE_ID, Visibility.VISIBLE));
        a.add(new NPCFacePlayerScriptAction(DAVE_ID));
        a.add(new WaitScriptAction(30));

        // slide the camera up to reveal him in the light
        a.add(new CameraPanScriptAction(140, 2));
        a.add(new WaitScriptAction(30));

        a.add(new TextboxScriptAction() {{
            addText("Tyson: Stay back!");
            addText("Dave: What? Come on, it's me, Dave!");
            addText("Tyson: I'm not sure *what* you are!");
            addText("Dave: I'm your friend! Please help me!");
            addText("Tyson: ...");
            addText("Dave: I'm in so much pain! I'm so...");
            addText("Dave: ...HUNGRY");
        }});

        a.add(new WaitScriptAction(30));

        // Dave rushes Tyson
        a.add(new NPCStepWalkScriptAction(DAVE_ID, Direction.DOWN, 7 * 48 - 60, 9, SoundEffect.PLAYER_STEP_DIRT, 90));

        // cut to the death pose
        a.add(new ScriptAction() {
            @Override
            public ScriptState execute() {
                SoundManager.play(SoundEffect.SLASH);
                for (GameListener listener : listeners) {
                    listener.onEndingDeath();
                }
                return ScriptState.COMPLETED;
            }
        });

        return a;
    }
}
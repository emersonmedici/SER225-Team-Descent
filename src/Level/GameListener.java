package Level;

public interface GameListener {
    void onWin();
    void onRestart();
    // the player was just killed by this monster: plays the jumpscare, then restarts
    void onPlayerKilled(Screens.JumpscareScreen.Monster monster);
    void onPrologueCutscene();
    void onPrologueGameplayStarted();
    void onPrologueCompleted();
    void onElevatorDrop();
    void onCutscene1Completed();
    void onLevel1Completed();
    void onLevel2Completed();
    void onLobbyTraversedTest();
    void onEndingDeath();
    void onEnterFinalCutscene();
}

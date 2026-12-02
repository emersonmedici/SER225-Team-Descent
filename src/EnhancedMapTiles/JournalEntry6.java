package EnhancedMapTiles;

import Utils.Point;

public class JournalEntry6 extends JournalEntry {
    public JournalEntry6(Point location) {
        super(location, 6);
    }

    @Override
    public String[] getInspectionDialogue() {
        return new String[] {
            "Tyson: Holy crap, that crazy scientist was trying to \nrecreate his dead son!",
            "Tyson: His son named… Dave? Oh no…"
        };
    }

}

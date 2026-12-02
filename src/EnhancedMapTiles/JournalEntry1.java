package EnhancedMapTiles;

import Utils.Point;

public class JournalEntry1 extends JournalEntry {
    public JournalEntry1(Point location) {
        super(location, 1);
    }

    @Override
    public String[] getInspectionDialogue() {
        return new String[] {
            "Tyson: This place was used for secret science \nexperiments?",
        };
    }


}

package EnhancedMapTiles;

import Utils.Point;

public class JournalEntry5 extends JournalEntry {
    public JournalEntry5(Point location) {
        super(location, 5);
    }

    @Override
    public String[] getInspectionDialogue() {
        return new String[] {
            "Tyson: Dang, it sounds like the loss of his son drove \nthat scientist totally mad.",
        };
    }

}

package EnhancedMapTiles;

import Utils.Point;

public class JournalEntry3 extends JournalEntry {
    public JournalEntry3(Point location) {
        super(location, 3);
    }

    @Override
    public String[] getInspectionDialogue() {
        return new String[] {
            "Tyson: These scientists were creating weird ugly \ncreatures!? I do NOT like where this is going.",
        };
    }

}

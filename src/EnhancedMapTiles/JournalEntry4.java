package EnhancedMapTiles;

import Utils.Point;

public class JournalEntry4 extends JournalEntry {
    public JournalEntry4(Point location) {
        super(location, 4);
    }

    @Override
    public String[] getInspectionDialogue() {
        return new String[] {
            "Tyson: I'd better watch out for those slugs, I don't \nwant any monsters eating me and wearing MY face!",
            "Tyson: Why the hell would anybody create such a \nthing?"
        };
    }


}

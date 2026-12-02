package EnhancedMapTiles;

import Utils.Point;

public class JournalEntry7 extends JournalEntry {
    public JournalEntry7(Point location) {
        super(location, 7);
    }

    @Override
    public String[] getInspectionDialogue() {
        return new String[] {
            "Tyson: This must be the lab, and it's probably crawling \nwith those monsters.",
            "Tyson: A mad scientist's monsters. That ate him alive. \nAnd can wear his skin.",
            "Tyson: Great. I'm never gonna make it back to Dave, \nnow…"
        };
    }

}

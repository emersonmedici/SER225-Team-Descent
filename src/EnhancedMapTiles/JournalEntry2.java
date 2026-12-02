package EnhancedMapTiles;

import Utils.Point;

public class JournalEntry2 extends JournalEntry {
    public JournalEntry2(Point location) {
        super(location, 2);
    }

    @Override
    public String[] getInspectionDialogue() {
        return new String[] {
            "Tyson: That scientist Jack sounds pretty unstable.",
            "Tyson: This must be one of his “obscure passcodes.” \nto unlock the doors.",
            "Tyson: Where's this “labyrinthian laboratory,” anyway?"
        };
    }

}

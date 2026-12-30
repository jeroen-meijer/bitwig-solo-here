package jfk.mods.solohere;

enum Gesture {
    SOLO(true, false, "Hold to solo here"),
    MIX(false, false, "Hold to hear in the mix"),
    TOGGLE_SOLO(true, true, "Toggle solo here"),
    TOGGLE_MIX(false, true, "Toggle in the mix");

    final boolean solo;
    final boolean toggle;
    final String hint;

    Gesture(boolean solo, boolean toggle, String hint) {
        this.solo = solo;
        this.toggle = toggle;
        this.hint = hint;
    }

    boolean ends(Gesture previous) {
        return previous.toggle && (!toggle || this == previous);
    }
}

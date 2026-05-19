package net.voidgroup.wad.wad.lump;

public record LumpRange(String start, String end) {
    public static final LumpRange SPRITES = new LumpRange(KnownLumps.SPRITES_START, KnownLumps.SPRITES_END);

    public State newState() {
        return new State();
    }

    public class State {
        private boolean active;

        public boolean match(Lump lump) {
            if(start.equals(lump.name())) {
                active = true;
                return true;
            }
            if(end.equals(lump.name())) {
                active = false;
                return true;
            }
            return false;
        }

        public boolean isActive() {
            return active;
        }
    }
}

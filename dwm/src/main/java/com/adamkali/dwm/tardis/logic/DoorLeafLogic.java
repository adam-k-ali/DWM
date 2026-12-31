package com.adamkali.dwm.tardis.logic;

/**
 * Which door leaves open or close for a click. The left leaf opens first, and the right leaf is never
 * open without it.
 */
public final class DoorLeafLogic {
    /** The leaf (or both) the player is looking at. */
    public enum Aim {
        LEFT,
        RIGHT,
        BOTH
    }

    public record Leaves(boolean left, boolean right) {
        public static final Leaves CLOSED = new Leaves(false, false);
        public static final Leaves LEFT_ONLY = new Leaves(true, false);
        public static final Leaves OPEN = new Leaves(true, true);

        public int openCount() {
            return (left ? 1 : 0) + (right ? 1 : 0);
        }
    }

    private DoorLeafLogic() {
    }

    public static Leaves next(Leaves current, Aim aim) {
        boolean allOpen = current.left() && current.right();
        return switch (aim) {
            case LEFT -> current.left() ? Leaves.CLOSED : Leaves.LEFT_ONLY;
            case RIGHT -> allOpen ? Leaves.LEFT_ONLY : Leaves.OPEN;
            case BOTH -> allOpen ? Leaves.CLOSED : Leaves.OPEN;
        };
    }

    /**
     * The aim for an exterior with one door (the TT Capsule), which works both leaves inside: opening it
     * opens both, and closing it shuts whatever is open.
     */
    public static Aim singleDoorAim(boolean leftOpen) {
        return leftOpen ? Aim.LEFT : Aim.BOTH;
    }

    /** True when going from {@code current} to {@code next} opens a leaf. */
    public static boolean opensAny(Leaves current, Leaves next) {
        return (next.left() && !current.left()) || (next.right() && !current.right());
    }
}

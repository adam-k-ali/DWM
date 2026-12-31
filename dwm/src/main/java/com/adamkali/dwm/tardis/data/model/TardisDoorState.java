package com.adamkali.dwm.tardis.data.model;

/**
 * Door leaves shared by the exterior and interior doors. {@link #isOpen}/{@link #doorSwing} is the left
 * (primary) leaf; the right leaf is never open without it.
 */
public class TardisDoorState {
    public boolean isOpen;
    public float doorSwing;
    public boolean rightOpen;
    public float rightDoorSwing;

    public TardisDoorState() {
        this.isOpen = false;
        this.doorSwing = 0.0f;
        this.rightOpen = false;
        this.rightDoorSwing = 0.0f;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof TardisDoorState) {
            TardisDoorState other = (TardisDoorState) obj;
            return this.isOpen == other.isOpen && this.doorSwing == other.doorSwing
                    && this.rightOpen == other.rightOpen && this.rightDoorSwing == other.rightDoorSwing;
        }
        return false;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(isOpen, doorSwing, rightOpen, rightDoorSwing);
    }

    @Override
    public String toString() {
        return "TardisDoorState [isOpen=" + isOpen + ", doorSwing=" + doorSwing
                + ", rightOpen=" + rightOpen + ", rightDoorSwing=" + rightDoorSwing + ']';
    }
}

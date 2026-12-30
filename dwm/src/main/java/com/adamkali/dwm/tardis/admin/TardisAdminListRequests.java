package com.adamkali.dwm.tardis.admin;

/**
 * Tracks the console's list requests: which reply is still current, and whether the operator asked for different
 * rows since the last reply was shown.
 */
public final class TardisAdminListRequests {
    private int latest;
    private boolean operatorChanged;

    /**
     * The operator changed the search, filter or page. Replies already on their way are out of date from this
     * moment, even if the new request has not been sent yet.
     */
    public void operatorChanged() {
        latest++;
        operatorChanged = true;
    }

    /** The id for a request about to be sent. */
    public int nextId() {
        return ++latest;
    }

    public boolean isCurrent(int requestId) {
        return requestId == latest;
    }

    /**
     * True once after {@link #operatorChanged}: the selection must then be one of the rows now shown. A routine
     * refresh leaves the selection alone.
     */
    public boolean takeOperatorChange() {
        boolean changed = operatorChanged;
        operatorChanged = false;
        return changed;
    }
}

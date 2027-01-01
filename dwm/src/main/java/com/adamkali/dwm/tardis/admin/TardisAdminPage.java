package com.adamkali.dwm.tardis.admin;

import java.util.List;
import net.minecraft.network.FriendlyByteBuf;

/**
 * One page of the console's TARDIS list, so a large server never sends every TARDIS in one packet.
 *
 * @param entries   the rows of this page, at most {@link TardisAdminLogic#PAGE_SIZE}
 * @param page      zero-based, already clamped to the pages that exist
 * @param pageCount at least 1, even when nothing matches
 * @param total     every TARDIS on the server, ignoring the search and filter; likewise {@code owned} and
 *                  {@code inFlight}
 */
public record TardisAdminPage(
        List<TardisAdminEntry> entries,
        int page,
        int pageCount,
        int total,
        int owned,
        int inFlight
) {
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(entries.size());
        for (TardisAdminEntry entry : entries) {
            entry.write(buf);
        }
        buf.writeVarInt(page);
        buf.writeVarInt(pageCount);
        buf.writeVarInt(total);
        buf.writeVarInt(owned);
        buf.writeVarInt(inFlight);
    }

    public static TardisAdminPage read(FriendlyByteBuf buf) {
        return new TardisAdminPage(
                AdminBuffers.readList(buf, b -> TardisAdminEntry.read(b)),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt()
        );
    }
}

package com.adamkali.dwm.tardis.admin;

import com.adamkali.dwm.tardis.data.model.TardisExteriorLocation;
import com.adamkali.dwm.tardis.data.model.TardisWaypoint;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

/**
 * Everything the operator console shows for the selected TARDIS.
 *
 * @param exterior stored exterior location; null when the TARDIS has never landed. While in flight this is where it
 *                 left from
 * @param interior interior plot anchor in {@code dwm:tardis}; null when no plot has been allocated
 * @param history  departure points, newest first
 */
public record TardisAdminDetail(
        TardisAdminEntry entry,
        @Nullable TardisExteriorLocation exterior,
        @Nullable BlockPos interior,
        int addedRooms,
        boolean doorsLocked,
        boolean cloaked,
        int artron,
        List<TardisExteriorLocation> history,
        List<TardisWaypoint> waypoints
) {
    public void write(FriendlyByteBuf buf) {
        entry.write(buf);
        buf.writeNullable(exterior, (b, value) -> writeLocation(b, value));
        buf.writeNullable(interior, (b, value) -> b.writeBlockPos(value));
        buf.writeVarInt(addedRooms);
        buf.writeBoolean(doorsLocked);
        buf.writeBoolean(cloaked);
        buf.writeVarInt(artron);
        buf.writeVarInt(history.size());
        for (TardisExteriorLocation location : history) {
            writeLocation(buf, location);
        }
        buf.writeVarInt(waypoints.size());
        for (TardisWaypoint value : waypoints) {
            buf.writeUUID(value.id);
            buf.writeUtf(value.name);
            writeLocation(buf, new TardisExteriorLocation(value.dimension, value.x, value.y, value.z, value.rotation));
        }
    }

    public static TardisAdminDetail read(FriendlyByteBuf buf) {
        return new TardisAdminDetail(
                TardisAdminEntry.read(buf),
                buf.readNullable(b -> readLocation(b)),
                buf.readNullable(b -> b.readBlockPos()),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readVarInt(),
                AdminBuffers.readList(buf, b -> readLocation(b)),
                AdminBuffers.readList(buf, b -> {
                    var id = b.readUUID();
                    String name = b.readUtf();
                    TardisExteriorLocation at = readLocation(b);
                    return new TardisWaypoint(id, name, at.dimension, at.x, at.y, at.z, at.rotation);
                })
        );
    }

    public static void writeLocation(FriendlyByteBuf buf, TardisExteriorLocation location) {
        buf.writeUtf(location.dimension);
        buf.writeInt(location.x);
        buf.writeInt(location.y);
        buf.writeInt(location.z);
        buf.writeVarInt(location.rotation);
    }

    public static TardisExteriorLocation readLocation(FriendlyByteBuf buf) {
        return new TardisExteriorLocation(buf.readUtf(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readVarInt());
    }
}

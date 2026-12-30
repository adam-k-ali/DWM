package com.adamkali.dwm.tardis.admin;

import com.adamkali.dwm.tardis.data.model.TardisChameleonVariant;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

/**
 * One row of the operator console's TARDIS list.
 *
 * @param ownerUuid null when unclaimed
 * @param ownerName null when unclaimed, or when the server has no cached name for the owner
 * @param dimension exterior dimension id, or null when the TARDIS has never landed
 */
public record TardisAdminEntry(
        UUID id,
        @Nullable UUID ownerUuid,
        @Nullable String ownerName,
        TardisChameleonVariant variant,
        TardisTravelPhase phase,
        @Nullable String dimension
) {
    /** First block of the UUID, enough to tell TARDISes apart on screen. */
    public String shortId() {
        return id.toString().substring(0, 8);
    }

    public boolean inFlight() {
        return phase.isTraveling();
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUUID(id);
        buf.writeNullable(ownerUuid, (b, value) -> b.writeUUID(value));
        buf.writeNullable(ownerName, (b, value) -> b.writeUtf(value));
        buf.writeEnum(variant);
        buf.writeEnum(phase);
        buf.writeNullable(dimension, (b, value) -> b.writeUtf(value));
    }

    public static TardisAdminEntry read(FriendlyByteBuf buf) {
        return new TardisAdminEntry(
                buf.readUUID(),
                buf.readNullable(b -> b.readUUID()),
                buf.readNullable(b -> b.readUtf()),
                buf.readEnum(TardisChameleonVariant.class),
                buf.readEnum(TardisTravelPhase.class),
                buf.readNullable(b -> b.readUtf())
        );
    }
}

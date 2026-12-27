package com.adamkali.dwm.network;

import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.logic.ArtronLogic;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Owner-only S2C count of Artron Capacitors in the player's own TARDIS, for the item tooltip. */
public record SyncArtronCapacitorsS2CPayload(int fitted) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncArtronCapacitorsS2CPayload> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.SYNC_ARTRON_CAPACITORS_PACKET_ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncArtronCapacitorsS2CPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SyncArtronCapacitorsS2CPayload::fitted,
                    SyncArtronCapacitorsS2CPayload::new
            );

    /** Sends the count when a player joins. {@link #sendTo} covers later changes. */
    static void registerJoinSync() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendTo(handler.player));
    }

    public static void sendTo(ServerPlayer player) {
        if (!ServerPlayNetworking.canSend(player, ID)) {
            return;
        }
        int fitted = ArtronLogic.capacitors(TardisDataLoader.findOwnedBy(player.getUUID()).orElse(null));
        ServerPlayNetworking.send(player, new SyncArtronCapacitorsS2CPayload(fitted));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}

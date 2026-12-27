package com.adamkali.dwm.network;

import com.adamkali.dwm.item.SonicSurveyLogic;
import com.adamkali.dwm.item.SurveyTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** S2C ores and chests found by a sonic Survey pulse. Sent only to the player who used it. */
public record SonicSurveyS2CPayload(List<SonicSurveyLogic.Hit> hits) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SonicSurveyS2CPayload> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.SONIC_SURVEY_PACKET_ID);

    private static final StreamCodec<RegistryFriendlyByteBuf, SonicSurveyLogic.Hit> HIT_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SonicSurveyLogic.Hit::pos,
            SurveyTarget.STREAM_CODEC, SonicSurveyLogic.Hit::target,
            SonicSurveyLogic.Hit::new
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SonicSurveyS2CPayload> CODEC = StreamCodec.composite(
            HIT_CODEC.apply(ByteBufCodecs.list()), SonicSurveyS2CPayload::hits,
            SonicSurveyS2CPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}

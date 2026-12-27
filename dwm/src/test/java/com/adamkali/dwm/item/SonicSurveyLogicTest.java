package com.adamkali.dwm.item;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.network.SonicSurveyS2CPayload;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SonicSurveyLogicTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void cooldown_isThirtyFiveSecondsFromThePulse() {
        assertEquals(700, SonicSurveyLogic.cooldownRemaining(1000, 1000));
        assertEquals(1, SonicSurveyLogic.cooldownRemaining(1699, 1000));
        assertEquals(0, SonicSurveyLogic.cooldownRemaining(1700, 1000));
    }

    @Test
    void cooldown_ignoresAPulseFromAnotherWorldsFuture() {
        assertEquals(0, SonicSurveyLogic.cooldownRemaining(10, 50_000));
    }

    @Test
    void message_namesWhatWasFound() {
        assertEquals("dwm.sonic.survey.nothing", SonicSurveyLogic.messageKey(false, 0));
        assertEquals("dwm.sonic.survey.ores", SonicSurveyLogic.messageKey(true, 0));
        assertEquals("dwm.sonic.survey.chest", SonicSurveyLogic.messageKey(false, 1));
        assertEquals("dwm.sonic.survey.chests", SonicSurveyLogic.messageKey(false, 2));
        assertEquals("dwm.sonic.survey.ores_and_chest", SonicSurveyLogic.messageKey(true, 1));
        assertEquals("dwm.sonic.survey.ores_and_chests", SonicSurveyLogic.messageKey(true, 3));
    }

    @Test
    void payload_roundTrips() {
        SonicSurveyS2CPayload payload = new SonicSurveyS2CPayload(List.of(
                new SonicSurveyLogic.Hit(new BlockPos(1, -60, 3), SurveyTarget.ZEITON),
                new SonicSurveyLogic.Hit(new BlockPos(-4, 5, 6), SurveyTarget.CHEST)));
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        SonicSurveyS2CPayload.CODEC.encode(buf, payload);
        assertEquals(payload, SonicSurveyS2CPayload.CODEC.decode(buf));
        assertEquals(0, buf.readableBytes());
    }
}

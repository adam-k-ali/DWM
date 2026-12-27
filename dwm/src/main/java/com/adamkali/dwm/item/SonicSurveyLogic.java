package com.adamkali.dwm.item;

import com.adamkali.dwm.analytics.DWMStatistics;
import com.adamkali.dwm.network.SonicSurveyS2CPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Survey pulse: finds every ore and chest within {@link #RADIUS} blocks and shows them to the player who sent it. */
public final class SonicSurveyLogic {
    public static final int RADIUS = 8;
    public static final int OUTLINE_TICKS = 5 * 20;
    /** Counted from the pulse: the outlines, then 30 seconds of recharging. */
    public static final int COOLDOWN_TICKS = OUTLINE_TICKS + 30 * 20;
    public static final String RECHARGING_KEY = "dwm.sonic.survey.recharging";
    private static final String FOUND_KEY = "dwm.sonic.survey.";

    private static final Map<UUID, Long> LAST_PULSE_GAME_TIME = new ConcurrentHashMap<>();

    private SonicSurveyLogic() {
    }

    public record Hit(BlockPos pos, SurveyTarget target) {
    }

    /** Pulses for {@code player}, or tells them why not. Finding nothing still uses the charge. */
    public static void trySurvey(ServerPlayer player, ItemStack stack) {
        if (!SonicStateLogic.isUnlocked(stack, SonicFieldMode.SURVEY)) {
            player.sendOverlayMessage(Component.translatable(
                    SonicStateLogic.SETTING_NOT_INSTALLED_DETAIL_KEY,
                    Component.translatable(SonicFieldMode.SURVEY.translationKey())
            ));
            return;
        }
        long gameTime = player.level().getGameTime();
        Long lastPulse = LAST_PULSE_GAME_TIME.get(player.getUUID());
        int remaining = lastPulse == null ? 0 : cooldownRemaining(gameTime, lastPulse);
        if (remaining > 0) {
            player.sendOverlayMessage(Component.translatable(RECHARGING_KEY, (remaining + 19) / 20));
            return;
        }
        LAST_PULSE_GAME_TIME.put(player.getUUID(), gameTime);
        List<Hit> hits = scan(player.level(), player.blockPosition());
        ServerPlayNetworking.send(player, new SonicSurveyS2CPayload(hits));
        player.sendOverlayMessage(Component.translatable(messageKey(player.level(), hits)));
        player.awardStat(DWMStatistics.SONIC_SCREWDRIVER_USE);
    }

    /**
     * Ticks until the next pulse. A pulse in the future belongs to another world opened in the same game, so it
     * does not count.
     */
    public static int cooldownRemaining(long gameTime, long lastPulse) {
        if (lastPulse > gameTime) {
            return 0;
        }
        return (int) Math.max(0L, COOLDOWN_TICKS - (gameTime - lastPulse));
    }

    public static List<Hit> scan(BlockGetter level, BlockPos center) {
        List<Hit> hits = new ArrayList<>();
        for (BlockPos pos : BlockPos.withinManhattan(center, RADIUS, RADIUS, RADIUS)) {
            if (pos.distSqr(center) > RADIUS * RADIUS) {
                continue;
            }
            SurveyTarget target = SurveyTarget.of(level.getBlockState(pos));
            if (target != null) {
                hits.add(new Hit(pos.immutable(), target));
            }
        }
        return hits;
    }

    /** One of six messages: nothing, ores, one chest, several chests, or ores with either. */
    static String messageKey(BlockGetter level, List<Hit> hits) {
        boolean ores = false;
        int chests = 0;
        for (Hit hit : hits) {
            if (hit.target() != SurveyTarget.CHEST) {
                ores = true;
            } else if (!isSecondHalf(level, hit, hits)) {
                chests++;
            }
        }
        return messageKey(ores, chests);
    }

    static String messageKey(boolean ores, int chests) {
        String chestPart = chests == 0 ? "" : chests == 1 ? "chest" : "chests";
        if (!ores) {
            return FOUND_KEY + (chests == 0 ? "nothing" : chestPart);
        }
        return FOUND_KEY + (chests == 0 ? "ores" : "ores_and_" + chestPart);
    }

    /** A double chest is one chest, unless the pulse only reached its right half. */
    private static boolean isSecondHalf(BlockGetter level, Hit hit, List<Hit> hits) {
        BlockState state = level.getBlockState(hit.pos());
        if (!state.hasProperty(ChestBlock.TYPE) || state.getValue(ChestBlock.TYPE) != ChestType.RIGHT) {
            return false;
        }
        BlockPos other = hit.pos().relative(ChestBlock.getConnectedDirection(state));
        return hits.stream().anyMatch(candidate -> candidate.pos().equals(other));
    }

    /** Test helper. */
    public static void clearCooldowns() {
        LAST_PULSE_GAME_TIME.clear();
    }
}

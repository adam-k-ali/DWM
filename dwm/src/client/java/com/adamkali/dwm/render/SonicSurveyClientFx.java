package com.adamkali.dwm.render;

import com.adamkali.dwm.item.SonicSurveyLogic;
import com.adamkali.dwm.item.SurveyTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Outlines, seen through walls, of what the player's last sonic Survey pulse found. */
public final class SonicSurveyClientFx {
    private static final int EDGE_COLOR = 0xFF08201F;
    private static final float EDGE_WIDTH = 6.0F;
    private static final float LINE_WIDTH = 3.0F;

    private static List<SonicSurveyLogic.Hit> hits = List.of();
    private static @Nullable Level surveyedLevel;
    private static long expiresAtGameTime;

    private SonicSurveyClientFx() {
    }

    public static void begin(Level level, List<SonicSurveyLogic.Hit> found) {
        hits = List.copyOf(found);
        surveyedLevel = level;
        expiresAtGameTime = level.getGameTime() + SonicSurveyLogic.OUTLINE_TICKS;
    }

    public static void clear() {
        hits = List.of();
        surveyedLevel = null;
        expiresAtGameTime = 0L;
    }

    public static int activeOutlines() {
        return hits.size();
    }

    /** Runs inside the client tick, whose gizmos stay on screen until the next one. */
    public static void clientTick(Level level) {
        if (hits.isEmpty()) {
            return;
        }
        if (level != surveyedLevel || level.getGameTime() >= expiresAtGameTime) {
            clear();
            return;
        }
        for (SonicSurveyLogic.Hit hit : hits) {
            BlockState state = level.getBlockState(hit.pos());
            // Mined or replaced since the pulse.
            if (SurveyTarget.of(state) == hit.target()) {
                outline(bounds(level, hit.pos(), state), hit.target().color());
            }
        }
    }

    private static AABB bounds(Level level, BlockPos pos, BlockState state) {
        VoxelShape shape = state.getShape(level, pos);
        return shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
    }

    private static void outline(AABB box, int color) {
        Gizmos.cuboid(box, GizmoStyle.stroke(EDGE_COLOR, EDGE_WIDTH)).setAlwaysOnTop();
        Gizmos.cuboid(box, GizmoStyle.stroke(ARGB.opaque(color), LINE_WIDTH)).setAlwaysOnTop();
    }
}

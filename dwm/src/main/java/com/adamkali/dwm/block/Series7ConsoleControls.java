package com.adamkali.dwm.block;

import com.adamkali.dwm.block.FirstDoctorConsoleControls.InteractionPose;
import com.adamkali.dwm.block.FirstDoctorConsoleControls.LookTarget;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Where the controls of the Series 7 console sit: one mount and footprint box per control, from the Series 7
 * controls design board (the controls are Series 7 parts, not the First Doctor meshes, so nothing here derives
 * from {@link FirstDoctorConsoleControls}'s catalog). The desk they sit on: the Series 7 panel pivots at
 * y = 18, its deck bone at z = -14 (no Y squash, so the model is drawn at full height), and the two widget
 * rows lie at deck-local z = -7.5 (outer) and -2.5 (middle) on the deck top.
 *
 * <p>The geometry matches {@code Series7ConsoleBlockEntityRenderer}: centre, facing yaw, panel yaw about the
 * panel pivot, deck pitch about the deck pivot, then the control mount.
 */
public final class Series7ConsoleControls {
    /** Panel pivot Y in model pixels (the {@code Panel1..6} pivots of {@code series_7_console.json}). */
    public static final float PANEL_PIVOT_Y_PX = 18.0F;
    /** Deck bone pivot, relative to the panel pivot. */
    public static final float DECK_PIVOT_Y_PX = 0.0F;
    public static final float DECK_PIVOT_Z_PX = -14.0F;
    /** Same 15 degree incline as the First Doctor deck. */
    public static final float DECK_PITCH_RAD = FirstDoctorConsoleControls.DECK_PITCH_RAD;

    /** Deck-local mount height: the top face of the deck cuboids. */
    public static final float MOUNT_Y_PX = 0.0F;
    /** Outer row (toward the player) and middle row, deck-local z. */
    public static final float OUTER_ROW_Z_PX = -7.5F;
    public static final float MIDDLE_ROW_Z_PX = -2.5F;
    /** Top row (the narrow 14 px plate), deck-local z. */
    public static final float TOP_ROW_Z_PX = 3.0F;

    /**
     * The control meshes (levers, dial, taps, gauge, faders, grip, dome, switch) are drawn at this fraction of the
     * design board's sizes about their mounts; their hit boxes shrink with them. The panes, dish and monitor keep
     * board size. Keep in step with {@code CONTROL_SCALE} in {@code tools/series7_controls/generate.py}.
     */
    public static final float CONTROL_SCALE = 0.45F;

    private static final float PX = 1.0F / 16.0F;
    /** Smallest interaction entity edge. Narrower than the First Doctor's 0.18 so the 2 px fader pitch stays separable. */
    private static final double MIN_ENTITY_BLOCKS = 0.1;

    private static final Map<LookTarget, ConsoleControlSpec> CATALOG = buildCatalog();

    private Series7ConsoleControls() {
    }

    /** Spec for {@code target}, or {@code null} for {@link LookTarget#NONE}. */
    public static @Nullable ConsoleControlSpec spec(LookTarget target) {
        if (target == null || target == LookTarget.NONE) {
            return null;
        }
        return CATALOG.get(target);
    }

    /** All interactive control specs (excludes {@link LookTarget#NONE}). */
    public static Collection<ConsoleControlSpec> specs() {
        return Collections.unmodifiableCollection(CATALOG.values());
    }

    public static AABB worldBoxForTarget(LookTarget target, BlockPos pos, Direction facing) {
        return unpaddedBoxFor(target, facing).move(pos.getX(), pos.getY(), pos.getZ());
    }

    /** Like {@link FirstDoctorConsoleControls#interactionPose}, flat controls get a usable entity (minimum 0.1 block). */
    public static @Nullable InteractionPose interactionPose(LookTarget target, BlockPos pos, Direction facing) {
        if (target == LookTarget.NONE) {
            return null;
        }
        AABB local = unpaddedBoxFor(target, facing);
        float width = (float) Math.max(Math.min(local.getXsize(), local.getZsize()), MIN_ENTITY_BLOCKS);
        float height = (float) Math.max(local.getYsize(), MIN_ENTITY_BLOCKS);
        Vec3 center = local.getCenter();
        return new InteractionPose(
                new Vec3(pos.getX() + center.x, pos.getY() + center.y - height * 0.5, pos.getZ() + center.z),
                width,
                height);
    }

    /** This console's layout for code that works on any console ({@link AbstractConsoleBlock#controls()}). */
    public static final ConsoleControlLayout LAYOUT = new ConsoleControlLayout() {
        @Override
        public @Nullable InteractionPose interactionPose(LookTarget target, BlockPos pos, Direction facing) {
            return Series7ConsoleControls.interactionPose(target, pos, facing);
        }

        @Override
        public AABB worldBoxForTarget(LookTarget target, BlockPos pos, Direction facing) {
            return Series7ConsoleControls.worldBoxForTarget(target, pos, facing);
        }
    };

    private static AABB unpaddedBoxFor(LookTarget target, Direction facing) {
        ConsoleControlSpec spec = spec(target);
        if (spec == null) {
            return new AABB(0, 0, 0, 0, 0, 0);
        }
        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;
        for (float x : new float[] {spec.minX(), spec.maxX()}) {
            for (float y : new float[] {spec.minY(), spec.maxY()}) {
                for (float z : new float[] {spec.minZ(), spec.maxZ()}) {
                    Vec3 p = controlLocalToBlockLocal(x, y, z, facing, spec);
                    minX = Math.min(minX, p.x);
                    minY = Math.min(minY, p.y);
                    minZ = Math.min(minZ, p.z);
                    maxX = Math.max(maxX, p.x);
                    maxY = Math.max(maxY, p.y);
                    maxZ = Math.max(maxZ, p.z);
                }
            }
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /** A point in a control's own mesh space, as a block-local position (block corner = origin). */
    static Vec3 controlLocalToBlockLocal(double px, double py, double pz, Direction facing, ConsoleControlSpec spec) {
        double x = px * spec.scale() + spec.mountX();
        double y = py * spec.scale() + spec.mountY();
        double z = pz * spec.scale() + spec.mountZ();

        double cosP = Math.cos(DECK_PITCH_RAD);
        double sinP = Math.sin(DECK_PITCH_RAD);
        double y1 = y * cosP - z * sinP + DECK_PIVOT_Y_PX;
        double z1 = y * sinP + z * cosP + DECK_PIVOT_Z_PX;

        double cos = Math.cos(spec.panelYaw());
        double sin = Math.sin(spec.panelYaw());
        double x2 = (x * cos + z1 * sin) * PX;
        double z2 = (-x * sin + z1 * cos) * PX;
        double y2 = (y1 + PANEL_PIVOT_Y_PX) * PX;

        float yawRad = (float) Math.toRadians(-Direction.getYRot(facing));
        double cosF = Math.cos(yawRad);
        double sinF = Math.sin(yawRad);
        return new Vec3(x2 * cosF + z2 * sinF + 0.5, y2, -x2 * sinF + z2 * cosF + 0.5);
    }

    private static Map<LookTarget, ConsoleControlSpec> buildCatalog() {
        EnumMap<LookTarget, ConsoleControlSpec> map = new EnumMap<>(LookTarget.class);
        float p1 = FirstDoctorConsoleControls.PANEL1_YAW_RAD;
        float p2 = FirstDoctorConsoleControls.PANEL2_YAW_RAD;
        float p3 = FirstDoctorConsoleControls.PANEL3_YAW_RAD;
        float p4 = FirstDoctorConsoleControls.PANEL4_YAW_RAD;
        float p5 = FirstDoctorConsoleControls.PANEL5_YAW_RAD;
        float p6 = FirstDoctorConsoleControls.PANEL6_YAW_RAD;
        // Mount (x, z) on the deck top and the control's own footprint box, in px, from the Series 7 controls
        // design board. The four fader readers share a 2.4 px pitch on the middle row.
        putScaled(map, LookTarget.OXYGEN_READER, p1, -3.0F, MIDDLE_ROW_Z_PX, -0.9F, 0, -2.5F, 0.9F, 2.1F, 2.5F);
        putScaled(map, LookTarget.PRESSURE_READER, p1, -1.0F, MIDDLE_ROW_Z_PX, -0.9F, 0, -2.5F, 0.9F, 2.1F, 2.5F);
        putScaled(map, LookTarget.TEMPERATURE_READER, p1, 1.0F, MIDDLE_ROW_Z_PX, -0.9F, 0, -2.5F, 0.9F, 2.1F, 2.5F);
        putScaled(map, LookTarget.RADIATION_READER, p1, 3.0F, MIDDLE_ROW_Z_PX, -0.9F, 0, -2.5F, 0.9F, 2.1F, 2.5F);
        // One box over the four big panes of the bottom and middle plates (the model draws all seven panes at deck
        // positions around the mount; the three small top panes are not clickable until controls can have several boxes).
        put(map, LookTarget.TELEPATHIC_CIRCUIT, p2, 0.0F, 0.0F, -12.0F, 0, -9.5F, 12.0F, 0.6F, -0.5F);
        // The navigation dish is drawn once at (0, middle row); each selector is its own crank on it.
        put(map, LookTarget.BIOME_SELECTOR, p3, 0.0F, MIDDLE_ROW_Z_PX, -5.4F, 0, -2.6F, -3.0F, 2.6F, -0.2F);
        put(map, LookTarget.WAYPOINT_SELECTOR, p3, 0.0F, MIDDLE_ROW_Z_PX, -1.8F, 0, -2.8F, 0.6F, 2.6F, -0.4F);
        put(map, LookTarget.PLAYER_LOCATOR, p3, 0.0F, MIDDLE_ROW_Z_PX, 2.6F, 0, -3.0F, 5.0F, 2.6F, -0.6F);
        put(map, LookTarget.PLANET_LOCATOR, p3, 0.0F, MIDDLE_ROW_Z_PX, -1.2F, 0, 0.8F, 1.2F, 2.6F, 3.2F);
        putScaled(map, LookTarget.COORDINATE_LOCK_X, p3, -6.0F, OUTER_ROW_Z_PX, -1.1F, 0, -1.1F, 1.1F, 3.0F, 1.1F);
        putScaled(map, LookTarget.COORDINATE_LOCK_Y, p3, 0.0F, OUTER_ROW_Z_PX, -1.1F, 0, -1.1F, 1.1F, 3.0F, 1.1F);
        putScaled(map, LookTarget.COORDINATE_LOCK_Z, p3, 6.0F, OUTER_ROW_Z_PX, -1.1F, 0, -1.1F, 1.1F, 3.0F, 1.1F);
        putScaled(map, LookTarget.CLOAK, p4, -9.2F, OUTER_ROW_Z_PX, -2.0F, 0, -1.6F, 2.0F, 2.9F, 1.6F);
        putScaled(map, LookTarget.DOOR_LOCK, p4, 9.2F, OUTER_ROW_Z_PX, -1.8F, 0, -1.8F, 1.8F, 1.95F, 1.8F);
        putScaled(map, LookTarget.REFUELER, p5, -6.6F, MIDDLE_ROW_Z_PX, -2.0F, 0, -2.0F, 2.0F, 0.6F, 2.0F);
        putScaled(map, LookTarget.ARS, p5, 5.6F, MIDDLE_ROW_Z_PX, -1.2F, 0, -2.5F, 1.2F, 8.6F, 2.5F);
        putScaled(map, LookTarget.CHAMELEON_CIRCUIT, p6, -5.5F, -5.5F, -4.5F, 0, -4.5F, 4.5F, 2.1F, 4.5F);
        putScaled(map, LookTarget.MATERIALISATION_LEVER, p6, 5.0F, -3.0F, -4.5F, 0, -3.0F, 4.5F, 9.3F, 3.0F);
        putScaled(map, LookTarget.FAST_RETURN, p6, 2.0F, -8.0F, -2.4F, 0, -2.0F, 2.4F, 1.4F, 2.0F);
        putScaled(map, LookTarget.STABILISERS, p6, 2.6F, TOP_ROW_Z_PX, -1.2F, 0, -2.5F, 1.2F, 6.4F, 2.5F);
        for (LookTarget target : LookTarget.interactiveValues()) {
            if (!map.containsKey(target)) {
                throw new IllegalStateException("Missing ConsoleControlSpec for " + target);
            }
        }
        return Map.copyOf(map);
    }

    /** Like {@link #put} for a mesh drawn at {@link #CONTROL_SCALE}: the footprint box scales about the mount. */
    private static void putScaled(
            Map<LookTarget, ConsoleControlSpec> map, LookTarget target, float panelYaw, float mountX, float mountZ,
            float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        float k = CONTROL_SCALE;
        put(map, target, panelYaw, mountX, mountZ, minX * k, minY * k, minZ * k, maxX * k, maxY * k, maxZ * k);
    }

    private static void put(
            Map<LookTarget, ConsoleControlSpec> map, LookTarget target, float panelYaw, float mountX, float mountZ,
            float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        map.put(target, new ConsoleControlSpec(
                target, panelYaw, 1.0F, mountX, MOUNT_Y_PX, mountZ, minX, minY, minZ, maxX, maxY, maxZ));
    }
}

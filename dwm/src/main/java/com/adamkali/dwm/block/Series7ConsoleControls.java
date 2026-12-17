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
 * Where the controls of the Series 7 console sit. The same twenty widget meshes, in the same panels, as the
 * First Doctor console, so each control's panel yaw, scale, mount x and hit box come from
 * {@link FirstDoctorConsoleControls}. What differs is the desk they sit on: the Series 7 panel pivots at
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

    private static final float PX = 1.0F / 16.0F;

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

    /** Same sizing rules as {@link FirstDoctorConsoleControls#interactionPose}: flat dials get a usable entity. */
    public static @Nullable InteractionPose interactionPose(LookTarget target, BlockPos pos, Direction facing) {
        if (target == LookTarget.NONE) {
            return null;
        }
        AABB local = unpaddedBoxFor(target, facing);
        float width = (float) Math.max(Math.min(local.getXsize(), local.getZsize()), 0.18);
        float height = (float) Math.max(local.getYsize(), 0.18);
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
        for (ConsoleControlSpec fd : FirstDoctorConsoleControls.specs()) {
            boolean outer = fd.mountY() == FirstDoctorConsoleControls.BOTTOM_MOUNT_Y_PX;
            map.put(fd.target(), new ConsoleControlSpec(
                    fd.target(), fd.panelYaw(), fd.scale(), fd.mountX(),
                    MOUNT_Y_PX, outer ? OUTER_ROW_Z_PX : MIDDLE_ROW_Z_PX,
                    fd.minX(), fd.minY(), fd.minZ(), fd.maxX(), fd.maxY(), fd.maxZ()));
        }
        for (LookTarget target : LookTarget.interactiveValues()) {
            if (!map.containsKey(target)) {
                throw new IllegalStateException("Missing ConsoleControlSpec for " + target);
            }
        }
        return Map.copyOf(map);
    }
}

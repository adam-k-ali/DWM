package com.adamkali.dwm.render;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.tardis.data.model.TardisChameleonVariant;
import com.adamkali.dwm.tardis.interior.TardisInteriorDoorShapes;
import com.adamkali.dwm.tardis.logic.DoorAimLogic;
import com.adamkali.dwm.tardis.logic.DoorLeafLogic.Aim;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Aims at door leaves placed by the renderers' own transforms, so {@link DoorAimLogic} cannot agree with
 * itself while disagreeing with what is drawn.
 */
class DoorAimRenderAlignmentTest {
    private static final BlockPos POS = new BlockPos(10, 64, -7);

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    /** World position of a model point given in pixels. */
    private static Vec3 world(PoseStack pose, double x, double y, double z) {
        Vector3f point = pose.last().pose().transformPosition(
                new Vector3f((float) x / 16, (float) y / 16, (float) z / 16));
        return new Vec3(point.x + POS.getX(), point.y + POS.getY(), point.z + POS.getZ());
    }

    @Test
    void exterior_theLeftDoorModelPartIsTheLeftLeaf() {
        TardisChameleonVariant variant = TardisChameleonVariant.FIRST_DOCTOR_BOX;
        double z = variant.getAperture().z() * 16;
        for (int rotation = 0; rotation < 16; rotation++) {
            PoseStack pose = new PoseStack();
            TardisBlockEntityRenderer.applyExteriorTransforms(pose, RotationSegment.convertToDegrees(rotation));
            Vec3 seam = world(pose, 0, 12, z);
            Vec3 outward = seam.subtract(Vec3.atCenterOf(POS)).multiply(1, 0, 1).normalize();
            Vec3 eye = seam.add(outward.scale(2.0));

            // LeftDoor hangs at +x and the right leaf at -x in every police box model.
            assertEquals(Aim.LEFT, DoorAimLogic.exterior(eye, world(pose, 2.5, 12, z), POS, rotation, variant),
                    "rotation " + rotation);
            assertEquals(Aim.RIGHT, DoorAimLogic.exterior(eye, world(pose, -2.5, 12, z), POS, rotation, variant),
                    "rotation " + rotation);
            assertEquals(Aim.BOTH, DoorAimLogic.exterior(eye, seam, POS, rotation, variant), "rotation " + rotation);
        }
    }

    @Test
    void interior_theLowModelXLeafIsTheLeftLeaf() {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (boolean series7 : new boolean[]{false, true}) {
                PoseStack pose = new PoseStack();
                TardisInteriorDoorBlockEntityRenderer.applyTransforms(pose, facing, series7
                        ? TardisInteriorDoorShapes.SERIES_7_MODEL_HEIGHT_BLOCKS
                        : TardisInteriorDoorShapes.MODEL_HEIGHT_BLOCKS);
                double z = series7 ? 3.5 : -7.0;
                // The seam is at model x = 8; classic Door2 and Series 7 Door1 hang below it.
                Vec3 seam = world(pose, 8, 16, z);
                Vec3 eye = seam.add(facing.getUnitVec3().scale(2.0));
                String name = facing + " series7=" + series7;

                assertEquals(Aim.LEFT, DoorAimLogic.interior(eye, world(pose, 0, 16, z), POS, facing, series7), name);
                assertEquals(Aim.RIGHT, DoorAimLogic.interior(eye, world(pose, 16, 16, z), POS, facing, series7), name);
                assertEquals(Aim.BOTH, DoorAimLogic.interior(eye, seam, POS, facing, series7), name);
            }
        }
    }
}

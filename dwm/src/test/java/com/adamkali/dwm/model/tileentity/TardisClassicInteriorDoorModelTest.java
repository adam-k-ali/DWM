package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.model.json.EntityModelJson;
import com.adamkali.dwm.model.json.TestModelLoading;
import com.adamkali.dwm.render.state.TardisRenderState;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import net.minecraft.client.model.geom.ModelPart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

class TardisClassicInteriorDoorModelTest {
    private static final float EPSILON = 1e-4f;

    @Test
    void swingAngles_sameLocalSignAndMatchExteriorMagnitude() {
        ModelPart root = TestModelLoading.bake(TardisClassicInteriorDoorModel.LAYER_LOCATION);
        TardisClassicInteriorDoorModel model = new TardisClassicInteriorDoorModel(root);
        ModelPart door1 = root.getChild("frame").getChild("Door1");
        ModelPart door2 = root.getChild("frame2").getChild("Door2");

        model.setupAnim(stateAt(0.0f));
        assertEquals(0.0f, door1.yRot, EPSILON);
        assertEquals(0.0f, door2.yRot, EPSILON);

        float expected = (float) (3.0 * Math.PI / 4.0);
        model.setupAnim(stateAt(1.0f));
        assertEquals(-expected, door1.yRot, EPSILON);
        assertEquals(-expected, door2.yRot, EPSILON);

        model.setupAnim(stateAt(0.5f));
        assertTrue(door1.yRot < 0.0f);
        assertTrue(door2.yRot < 0.0f);
    }

    private static TardisRenderState stateAt(float progress) {
        TardisRenderState state = new TardisRenderState();
        state.setDoorSwingProgress(progress);
        state.setRightDoorSwingProgress(progress);
        return state;
    }

    @Test
    void leftAndRightLeavesSwingIndependently() {
        ModelPart root = TestModelLoading.bake(TardisClassicInteriorDoorModel.LAYER_LOCATION);
        TardisClassicInteriorDoorModel model = new TardisClassicInteriorDoorModel(root);
        TardisRenderState state = new TardisRenderState();
        state.setDoorSwingProgress(1.0f);

        model.setupAnim(state);

        // Door2 is the leaf on the viewer's left from inside: the same physical leaf as the exterior's left.
        assertTrue(root.getChild("frame2").getChild("Door2").yRot < 0.0f);
        assertEquals(0.0f, root.getChild("frame").getChild("Door1").yRot, EPSILON);
    }

    @Test
    void texturedModelData_hasDoorHierarchy() {
        ModelPart root = EntityModelJson.loadClasspath(TardisClassicInteriorDoorModel.LAYER_LOCATION.model()).bakeRoot();
        assertTrue(root.hasChild("frame"));
        assertTrue(root.getChild("frame").hasChild("Door1"));
        assertTrue(root.hasChild("frame2"));
        assertTrue(root.getChild("frame2").hasChild("Door2"));
        assertTrue(root.getChild("frame2").getChild("Door2").hasChild("bone"));
        assertTrue(root.hasChild("jambs"));
    }

    @Test
    void renderShell_hidesDoorsDuringRenderThenRestoresVisibility() {
        ModelPart root = EntityModelJson.loadClasspath(TardisClassicInteriorDoorModel.LAYER_LOCATION.model()).bakeRoot();
        TardisClassicInteriorDoorModel model = new TardisClassicInteriorDoorModel(root);
        List<ModelPart> doors = model.getDoorParts();
        assertEquals(2, doors.size());

        boolean[] sawHidden = {false};
        VertexConsumer vertices = Mockito.mock(VertexConsumer.class, invocation -> {
            for (ModelPart door : doors) {
                assertFalse(door.visible, "doors must be hidden while shell renders");
            }
            sawHidden[0] = true;
            Class<?> returnType = invocation.getMethod().getReturnType();
            if (returnType.isInstance(invocation.getMock()) || returnType.equals(VertexConsumer.class)) {
                return invocation.getMock();
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });

        model.renderShell(new PoseStack(), vertices, 0, 0);

        assertTrue(sawHidden[0], "shell render should write geometry with doors hidden");
        for (ModelPart door : doors) {
            assertTrue(door.visible, "renderShell must restore door visibility in finally");
        }
    }

    @Test
    void getDoorParts_areNestedUnderFrames() {
        ModelPart root = EntityModelJson.loadClasspath(TardisClassicInteriorDoorModel.LAYER_LOCATION.model()).bakeRoot();
        TardisClassicInteriorDoorModel model = new TardisClassicInteriorDoorModel(root);
        List<ModelPart> doors = model.getDoorParts();
        assertEquals(root.getChild("frame").getChild("Door1"), doors.get(0));
        assertEquals(root.getChild("frame2").getChild("Door2"), doors.get(1));
        assertFalse(doors.contains(root.getChild("jambs")));
    }
}

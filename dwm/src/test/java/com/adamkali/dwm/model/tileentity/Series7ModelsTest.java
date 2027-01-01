package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.model.json.EntityModelCube;
import com.adamkali.dwm.model.json.EntityModelJson;
import net.minecraft.client.model.geom.ModelPart;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Series7ModelsTest {
    @Test
    void policeBoxDoorsKeepTheBankHierarchy() {
        ModelPart root = EntityModelJson.loadClasspath(Series7InteriorDoorModel.LAYER_LOCATION.model()).bakeRoot();
        assertTrue(root.getChild("frame").hasChild("Door1"));
        assertTrue(root.getChild("frame2").hasChild("Door2"));
        assertTrue(root.hasChild("jambs"));
    }

    @Test
    void policeBoxDoorsSitAtTheBackOfAnAngledTunnelUnderALitSign() {
        var file = EntityModelJson.loadClasspathFile(Series7InteriorDoorModel.LAYER_LOCATION.model());
        assertTrue(EntityModelJson.hasEmissiveCubes(file), "the POLICE BOX sign glows");
        ModelPart root = EntityModelJson.loadClasspath(Series7InteriorDoorModel.LAYER_LOCATION.model()).bakeRoot();
        ModelPart jambs = root.getChild("jambs");
        ModelPart left = jambs.getChild("tunnel_left");
        ModelPart right = jambs.getChild("tunnel_right");
        assertTrue(left.yRot > 0.1F && right.yRot < -0.1F, "tunnel walls turn in towards the doors");
        ModelPart door1 = root.getChild("frame").getChild("Door1");
        assertTrue(door1.z > 0.0F, "leaves are set back from the room face");
    }

    @Test
    void signLetteringKeepsAClearRowInsideItsBorder() throws IOException {
        var file = EntityModelJson.loadClasspathFile(Series7InteriorDoorModel.LAYER_LOCATION.model());
        EntityModelCube sign = file.parts().stream().filter(p -> p.name().equals("jambs")).findFirst().orElseThrow()
                .cubes().stream().filter(EntityModelCube::emissive).findFirst().orElseThrow();
        BufferedImage atlas;
        try (var in = Objects.requireNonNull(
                getClass().getResourceAsStream("/assets/dwm/textures/entity/series_7_doors.png"))) {
            atlas = ImageIO.read(in);
        }
        int texels = atlas.getWidth() / file.textureWidth().orElseThrow();
        // The room (north) face of the box UV layout starts one depth in from the cube's corner.
        int x0 = Math.round((sign.uv().u() + sign.size().z()) * texels);
        int y0 = Math.round((sign.uv().v() + sign.size().z()) * texels);
        int width = Math.round(sign.size().x() * texels);
        int height = Math.round(sign.size().y() * texels);
        int top = height;
        int bottom = -1;
        int left = width;
        int right = -1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if ((atlas.getRGB(x0 + x, y0 + y) >> 16 & 0xFF) > 200) {
                    top = Math.min(top, y);
                    bottom = Math.max(bottom, y);
                    left = Math.min(left, x);
                    right = Math.max(right, x);
                }
            }
        }
        assertEquals(2, top, "one border row, then one clear row above the lettering");
        assertEquals(height - 3, bottom, "one clear row, then one border row below the lettering");
        // The tunnel walls hide 2 columns at each end; column 2 is the visible border and column 3 stays clear.
        assertTrue(left >= 4 && right <= width - 5, "lettering is clear of the side borders: " + left + ".." + right);
    }

    @Test
    void rotorCrownHasSixYawStepsOfTiers() {
        ModelPart root = EntityModelJson.loadClasspath(TimeRotorCrownModel.LAYER_LOCATION.model()).bakeRoot();
        for (int k = 0; k < 6; k++) {
            assertTrue(root.hasChild("r" + k), "yaw step " + k);
        }
    }

    @Test
    void rotorCrownRingsTurnInAlternateDirections() {
        for (boolean emissive : new boolean[] {false, true}) {
            var file = EntityModelJson.loadClasspathFile(TimeRotorCrownModel.LAYER_LOCATION.model());
            // Baking through the test loader registers the animation; the studs' layer must hold the same parts.
            ModelPart body = com.adamkali.dwm.model.json.TestModelLoading.bake(TimeRotorCrownModel.LAYER_LOCATION);
            ModelPart root = emissive ? EntityModelJson.toEmissiveLayerDefinition(file).bakeRoot() : body;
            var state = new com.adamkali.dwm.render.state.TardisRenderState();
            state.setRotorSpinRadians(0.5F);

            new TimeRotorCrownModel(root).setupAnim(state);

            // The model is y-up: a negative turn is clockwise seen from above.
            assertEquals(-0.5F, root.getChild("ring_bottom").yRot, 1.0e-6F);
            assertEquals(0.5F, root.getChild("ring_middle").yRot, 1.0e-6F);
            assertEquals(-0.5F, root.getChild("ring_top").yRot, 1.0e-6F);
            assertEquals(0.0F, root.getChild("r0").yRot, 1.0e-6F, "the neck, dish and cap are fixed");
        }
    }

    @Test
    void policeBoxDoorsSwingOneLeafAtATime() {
        ModelPart root = com.adamkali.dwm.model.json.TestModelLoading.bake(Series7InteriorDoorModel.LAYER_LOCATION);
        var state = new com.adamkali.dwm.render.state.TardisRenderState();
        state.setDoorSwingProgress(1.0F);

        new Series7InteriorDoorModel(root).setupAnim(state);

        assertTrue(root.getChild("frame").getChild("Door1").yRot > 0.1F);
        org.junit.jupiter.api.Assertions.assertEquals(0.0F, root.getChild("frame2").getChild("Door2").yRot, 1.0e-6F);
    }
}

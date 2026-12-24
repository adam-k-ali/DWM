package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.model.json.EntityModelJson;
import net.minecraft.client.model.geom.ModelPart;
import org.junit.jupiter.api.Test;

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
    void rotorCrownHasSixYawStepsOfTiers() {
        ModelPart root = EntityModelJson.loadClasspath(TimeRotorCrownModel.LAYER_LOCATION.model()).bakeRoot();
        for (int k = 0; k < 6; k++) {
            assertTrue(root.hasChild("r" + k), "yaw step " + k);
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

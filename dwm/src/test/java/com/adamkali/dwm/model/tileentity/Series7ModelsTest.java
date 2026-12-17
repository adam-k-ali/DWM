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
    void rotorCrownHasSixYawStepsOfTiers() {
        ModelPart root = EntityModelJson.loadClasspath(TimeRotorCrownModel.LAYER_LOCATION.model()).bakeRoot();
        for (int k = 0; k < 6; k++) {
            assertTrue(root.hasChild("r" + k), "yaw step " + k);
        }
    }
}

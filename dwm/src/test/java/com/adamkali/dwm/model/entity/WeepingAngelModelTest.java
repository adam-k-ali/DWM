package com.adamkali.dwm.model.entity;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.model.json.TestModelLoading;
import com.adamkali.dwm.render.state.WeepingAngelRenderState;
import net.minecraft.client.model.geom.ModelPart;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeepingAngelModelTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void layerLocationUsesWeepingAngelId() {
        assertEquals("weeping_angel", WeepingAngelModel.LAYER_LOCATION.model().getPath());
        assertEquals("main", WeepingAngelModel.LAYER_LOCATION.layer());
    }

    @Test
    void meshHasHeadBodyMantleCloakAndJointedArms() {
        ModelPart root = TestModelLoading.bake(WeepingAngelModel.LAYER_LOCATION);
        for (String part : new String[] {"head", "body", "mantle", "cloak", "right_arm", "left_arm"}) {
            assertTrue(root.hasChild(part), part);
        }
        assertTrue(root.getChild("head").hasChild("peak"));
        assertTrue(root.getChild("right_arm").hasChild("forearm"));
        assertTrue(root.getChild("left_arm").hasChild("forearm"));
    }

    /** Building the model compiles every binding, so an unknown variable name fails here. */
    @Test
    void bindingsOnlyUseVariablesTheModelProvides() {
        ModelPart root = TestModelLoading.bake(WeepingAngelModel.LAYER_LOCATION);
        new WeepingAngelModel(root);
    }

    @Test
    void reachBlendsTheForearmsFromClaspedToOutstretched() {
        ModelPart root = TestModelLoading.bake(WeepingAngelModel.LAYER_LOCATION);
        WeepingAngelModel model = new WeepingAngelModel(root);
        ModelPart forearm = root.getChild("right_arm").getChild("forearm");

        WeepingAngelRenderState state = new WeepingAngelRenderState();
        state.reach = 0.0F;
        model.setupAnim(state);
        float clasped = forearm.xRot;

        state.reach = 1.0F;
        model.setupAnim(state);
        float outstretched = forearm.xRot;

        assertEquals(Math.toRadians(-88.0), clasped, 1.0E-3);
        assertEquals(Math.toRadians(-8.0), outstretched, 1.0E-3);
    }
}

package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.model.json.EntityModelFile;
import com.adamkali.dwm.model.json.EntityModelJson;
import com.adamkali.dwm.model.json.TestModelLoading;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.adamkali.dwm.tardis.logic.RotorColour;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeRotorColumnModelTest {
    @Test
    void bodyBakesHubAndAnimatedBeams() {
        ModelPart root = assertDoesNotThrow(() -> TestModelLoading.bake(TimeRotorColumnModel.LAYER_LOCATION));
        assertTrue(root.hasChild("hub_0"));
        assertTrue(root.hasChild("hub_rim"));
        assertTrue(root.getChild("time_rotor").hasChild("Time_middle"));
        assertFalse(root.hasChild("glass"), "the glass lives in its own file");
    }

    @Test
    void glassBakesTwelvePanes() {
        ModelPart root = assertDoesNotThrow(() -> TestModelLoading.bake(TimeRotorColumnGlassModel.LAYER_LOCATION));
        ModelPart glass = root.getChild("glass");
        for (int pane = 1; pane <= 12; pane++) {
            assertTrue(glass.hasChild("pane" + pane), "pane" + pane);
        }
    }

    @Test
    void beamsBobAndSpinWithTheConsoleChannels() {
        ModelPart root = TestModelLoading.bake(TimeRotorColumnModel.LAYER_LOCATION);
        TimeRotorColumnModel model = new TimeRotorColumnModel(root);
        TardisRenderState state = new TardisRenderState();
        state.setRotorBobOffset(-6.5F);
        state.setRotorSpinRadians(1.0F);
        model.setupAnim(state);
        ModelPart rotor = root.getChild("time_rotor");
        assertEquals(-6.5F, rotor.y, 1e-4F);
        assertEquals(1.0F, rotor.getChild("Time_middle").yRot, 1e-4F);

        model.setupAnim(new TardisRenderState());
        assertEquals(0.0F, rotor.y, 1e-4F);
        assertEquals(0.0F, rotor.getChild("Time_middle").yRot, 1e-4F);
    }

    @Test
    void emissiveLayerHoldsOnlyTheBeamsButKeepsTheAnimatedParts() {
        EntityModelFile file = EntityModelJson.loadClasspathFile(TimeRotorColumnModel.LAYER_LOCATION.model());
        assertTrue(EntityModelJson.hasEmissiveCubes(file));
        ModelPart root = EntityModelJson.toEmissiveLayerDefinition(file).bakeRoot();
        assertTrue(root.getChild("time_rotor").hasChild("Time_middle"), "the animation paths must still resolve");
        assertTrue(root.getChild("hub_0").isEmpty(), "the hub is not emissive");
        assertFalse(root.getChild("time_rotor").getChild("Time_middle").isEmpty(), "the beams are");
    }

    @Test
    void orangeTexturesAreTheDeclaredOnes() {
        assertEquals(TestModelLoading.texture(TimeRotorColumnModel.LAYER_LOCATION), TimeRotorColumnModel.texture(RotorColour.ORANGE));
        assertEquals(TestModelLoading.texture(TimeRotorColumnGlassModel.LAYER_LOCATION), TimeRotorColumnGlassModel.texture(RotorColour.ORANGE));
    }

    @Test
    void everyColourHasAnAtlasOfTheDeclaredSize() throws IOException {
        for (RotorColour colour : RotorColour.values()) {
            assertSize(TimeRotorColumnModel.texture(colour), 128, 128);
            assertSize(TimeRotorColumnGlassModel.texture(colour), 64, 128);
        }
        assertNotEquals(TimeRotorColumnModel.texture(RotorColour.ORANGE), TimeRotorColumnModel.texture(RotorColour.TURQUOISE));
        assertNotEquals(TimeRotorColumnGlassModel.texture(RotorColour.ORANGE), TimeRotorColumnGlassModel.texture(RotorColour.TURQUOISE));
    }

    @Test
    void turquoiseAtlasRecoloursTheBeamsButNotTheHub() throws IOException {
        BufferedImage orange = image(TimeRotorColumnModel.TEXTURE_ORANGE);
        BufferedImage turquoise = image(TimeRotorColumnModel.TEXTURE_TURQUOISE);
        int diff = 0;
        int same = 0;
        for (int y = 0; y < orange.getHeight(); y++) {
            for (int x = 0; x < orange.getWidth(); x++) {
                if (orange.getRGB(x, y) == turquoise.getRGB(x, y)) {
                    if ((orange.getRGB(x, y) >>> 24) != 0) {
                        same++;
                    }
                } else {
                    diff++;
                }
            }
        }
        assertTrue(diff > 0, "turquoise must differ from orange");
        assertTrue(same > 0, "the hub keeps its colours in both sets");
    }

    private static void assertSize(Identifier texture, int width, int height) throws IOException {
        BufferedImage image = image(texture);
        assertEquals(width, image.getWidth(), texture.toString());
        assertEquals(height, image.getHeight(), texture.toString());
    }

    private static BufferedImage image(Identifier texture) throws IOException {
        Path path = Path.of("src/client/resources/assets", texture.getNamespace(), texture.getPath());
        try (InputStream in = Files.newInputStream(path)) {
            return ImageIO.read(in);
        }
    }
}

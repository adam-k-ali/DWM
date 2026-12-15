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

class Series7ConsoleModelTest {
    @Test
    void bodyBakesStandSixDesksCollarAndAnimatedBeams() {
        ModelPart root = assertDoesNotThrow(() -> TestModelLoading.bake(Series7ConsoleModel.LAYER_LOCATION));
        for (int panel = 1; panel <= 6; panel++) {
            ModelPart desk = root.getChild("Panel" + panel);
            assertTrue(desk.hasChild("deck"), "Panel" + panel + " deck");
            assertTrue(desk.hasChild("rim"), "Panel" + panel + " rim");
        }
        assertTrue(root.hasChild("collar_0"));
        assertTrue(root.hasChild("foot_0"));
        assertTrue(root.getChild("time_rotor").hasChild("Time_middle"));
        assertFalse(root.hasChild("glass"), "the rotor glass lives in its own file");
        assertFalse(root.hasChild("stand_glass"), "so does the stand glass");
    }

    @Test
    void panelsAreSixtyDegreesApartAroundTheSamePivotAsTheControlsAssume() {
        ModelPart root = TestModelLoading.bake(Series7ConsoleModel.LAYER_LOCATION);
        for (int panel = 1; panel <= 6; panel++) {
            ModelPart p = root.getChild("Panel" + panel);
            assertEquals(18.0F, p.y, 1e-4F);
            assertEquals(Math.toRadians(60.0 * (panel - 1)), p.yRot, 1e-4F);
            ModelPart deck = p.getChild("deck");
            assertEquals(-14.0F, deck.z, 1e-4F);
            assertEquals(Math.toRadians(-15.0), deck.xRot, 1e-4F);
        }
    }

    @Test
    void glassBakesTheRotorTubeAndTheStandDrum() {
        ModelPart root = assertDoesNotThrow(() -> TestModelLoading.bake(Series7ConsoleGlassModel.LAYER_LOCATION));
        ModelPart tube = root.getChild("glass");
        for (int pane = 1; pane <= 12; pane++) {
            assertTrue(tube.hasChild("pane" + pane), "pane" + pane);
        }
        ModelPart drum = root.getChild("stand_glass");
        for (int pane = 1; pane <= 12; pane++) {
            assertTrue(drum.hasChild("stand_pane" + pane), "stand_pane" + pane);
        }
    }

    @Test
    void beamsBobAndSpinWithTheConsoleChannels() {
        ModelPart root = TestModelLoading.bake(Series7ConsoleModel.LAYER_LOCATION);
        Series7ConsoleModel model = new Series7ConsoleModel(root);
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
    void emissiveLayerHoldsTheBeamsAndLampsButKeepsTheAnimatedParts() {
        EntityModelFile file = EntityModelJson.loadClasspathFile(Series7ConsoleModel.LAYER_LOCATION.model());
        assertTrue(EntityModelJson.hasEmissiveCubes(file));
        ModelPart root = EntityModelJson.toEmissiveLayerDefinition(file).bakeRoot();
        assertTrue(root.getChild("time_rotor").hasChild("Time_middle"), "the animation paths must still resolve");
        assertTrue(root.getChild("collar_0").isEmpty(), "the collar is not emissive");
        assertFalse(root.getChild("time_rotor").getChild("Time_middle").isEmpty(), "the beams are");
        assertFalse(root.getChild("Panel1").getChild("deck").isEmpty(), "the desk lamps are");
    }

    @Test
    void orangeTexturesAreTheDeclaredOnes() {
        assertEquals(TestModelLoading.texture(Series7ConsoleModel.LAYER_LOCATION), Series7ConsoleModel.texture(RotorColour.ORANGE));
        assertEquals(TestModelLoading.texture(Series7ConsoleGlassModel.LAYER_LOCATION), Series7ConsoleGlassModel.texture(RotorColour.ORANGE));
    }

    @Test
    void everyColourHasAnAtlasOfTheDeclaredSize() throws IOException {
        for (RotorColour colour : RotorColour.values()) {
            assertSize(Series7ConsoleModel.texture(colour), 128, 128);
            assertSize(Series7ConsoleGlassModel.texture(colour), 64, 64);
        }
        assertNotEquals(Series7ConsoleModel.texture(RotorColour.ORANGE), Series7ConsoleModel.texture(RotorColour.TURQUOISE));
        assertNotEquals(Series7ConsoleGlassModel.texture(RotorColour.ORANGE), Series7ConsoleGlassModel.texture(RotorColour.TURQUOISE));
    }

    @Test
    void turquoiseAtlasRecoloursTheLightsButNotTheMetal() throws IOException {
        BufferedImage orange = image(Series7ConsoleModel.TEXTURE_ORANGE);
        BufferedImage turquoise = image(Series7ConsoleModel.TEXTURE_TURQUOISE);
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
        assertTrue(same > 0, "the metal keeps its colours in both sets");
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

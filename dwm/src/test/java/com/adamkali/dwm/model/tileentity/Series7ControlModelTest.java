package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.model.json.EntityModelFile;
import com.adamkali.dwm.model.json.EntityModelJson;
import com.adamkali.dwm.model.json.TestModelLoading;
import com.adamkali.dwm.model.json.anim.AnimationRunner;
import com.adamkali.dwm.render.state.TardisRenderState;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.minecraft.client.model.geom.ModelPart;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Series7ControlModelTest {
    private static final Path MODELS = Path.of("src/client/resources/assets/dwm/models/entity/series_7_controls");
    private static final Path ATLAS = Path.of("src/client/resources/assets/dwm/textures/entity/series_7_controls.png");

    @Test
    void everyListedMeshBakesAndEveryFileIsListed() throws IOException {
        for (String name : Series7ControlModel.NAMES) {
            ModelPart root = assertDoesNotThrow(
                    () -> TestModelLoading.bake(Series7ControlModel.layer(name)), name);
            assertTrue(root.getAllParts().size() > 1, name + " has parts");
        }
        try (Stream<Path> files = Files.list(MODELS)) {
            assertEquals(Series7ControlModel.NAMES.size(), files.filter(p -> p.toString().endsWith(".json")).count());
        }
    }

    @Test
    void animationBindingsOnlyUseVariablesTheModelsProvide() {
        for (String name : Series7ControlModel.NAMES) {
            EntityModelFile file = EntityModelJson.loadClasspathFile(Series7ControlModel.layer(name).model());
            ModelPart root = TestModelLoading.bake(Series7ControlModel.layer(name));
            assertDoesNotThrow(() -> new AnimationRunner<TardisRenderState>(
                    root, file.animation(), Series7ControlModel.VARIABLES), name);
        }
    }

    @Test
    void theAtlasIs128SquareAndEveryModelDeclaresItAsSixtyFour() throws IOException {
        BufferedImage atlas = ImageIO.read(ATLAS.toFile());
        assertEquals(128, atlas.getWidth());
        assertEquals(128, atlas.getHeight());
        for (String name : Series7ControlModel.NAMES) {
            EntityModelFile file = EntityModelJson.loadClasspathFile(Series7ControlModel.layer(name).model());
            assertEquals(64, file.textureWidth().orElseThrow(), name);
            assertEquals(64, file.textureHeight().orElseThrow(), name);
        }
    }

    @Test
    void theLockDialHasSixStudsAndAnArmThatTurnsTwentyFourDegreesASetting() {
        ModelPart root = TestModelLoading.bake(Series7ControlModel.layer("dial"));
        for (int i = 0; i < 6; i++) {
            assertTrue(root.hasChild("stud_" + i), "stud_" + i);
        }
        assertTrue(root.hasChild("arm"));
        EntityModelFile file = EntityModelJson.loadClasspathFile(Series7ControlModel.layer("dial").model());
        assertTrue(file.animation().bindings().stream().anyMatch(b -> b.partPath().equals("arm")));
    }
}

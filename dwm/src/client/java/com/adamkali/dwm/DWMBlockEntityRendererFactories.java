package com.adamkali.dwm;

import com.adamkali.dwm.block.entities.DWMBlockEntities;
import com.adamkali.dwm.render.ChalkboardBlockEntityRenderer;
import com.adamkali.dwm.render.FirstDoctorConsoleBlockEntityRenderer;
import com.adamkali.dwm.render.Series7ConsoleBlockEntityRenderer;
import com.adamkali.dwm.render.TardisBlockEntityRenderer;
import com.adamkali.dwm.render.TardisDecorBlockEntityRenderer;
import com.adamkali.dwm.render.TardisInteriorDoorBlockEntityRenderer;
import com.adamkali.dwm.render.TimeRotorColumnBlockEntityRenderer;
import com.adamkali.dwm.render.TimeRotorCrownBlockEntityRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

public class DWMBlockEntityRendererFactories {
    public static void initialize() {
        BlockEntityRendererRegistry.register(DWMBlockEntities.TARDIS_BLOCK_ENTITY, TardisBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(
                DWMBlockEntities.TARDIS_INTERIOR_DOOR_BLOCK_ENTITY,
                TardisInteriorDoorBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(
                DWMBlockEntities.FIRST_DOCTOR_CONSOLE_BLOCK_ENTITY,
                FirstDoctorConsoleBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(
                DWMBlockEntities.SERIES_7_CONSOLE_BLOCK_ENTITY,
                Series7ConsoleBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(
                DWMBlockEntities.TARDIS_DECOR_BLOCK_ENTITY,
                TardisDecorBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(
                DWMBlockEntities.CHALKBOARD_BLOCK_ENTITY,
                ChalkboardBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(
                DWMBlockEntities.TIME_ROTOR_COLUMN_BLOCK_ENTITY,
                TimeRotorColumnBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(
                DWMBlockEntities.TIME_ROTOR_CROWN_BLOCK_ENTITY,
                TimeRotorCrownBlockEntityRenderer::new);
    }
}

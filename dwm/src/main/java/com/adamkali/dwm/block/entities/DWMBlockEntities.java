package com.adamkali.dwm.block.entities;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.TardisMonitorBlock;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class DWMBlockEntities {
    public static final BlockEntityType<TardisBlockEntity> TARDIS_BLOCK_ENTITY =
            register("tardis", TardisBlockEntity::new, DWMBlocks.TARDIS_BLOCK);

    public static final BlockEntityType<TardisInteriorDoorBlockEntity> TARDIS_INTERIOR_DOOR_BLOCK_ENTITY =
            register("tardis_interior_door", TardisInteriorDoorBlockEntity::new,
                    DWMBlocks.TARDIS_INTERIOR_DOOR, DWMBlocks.SERIES_7_INTERIOR_DOOR);

    public static final BlockEntityType<FirstDoctorConsoleBlockEntity> FIRST_DOCTOR_CONSOLE_BLOCK_ENTITY =
            register("first_doctor_console", FirstDoctorConsoleBlockEntity::new, DWMBlocks.FIRST_DOCTOR_CONSOLE);

    public static final BlockEntityType<Series7ConsoleBlockEntity> SERIES_7_CONSOLE_BLOCK_ENTITY =
            register("series_7_console", Series7ConsoleBlockEntity::new, DWMBlocks.SERIES_7_CONSOLE);

    public static final BlockEntityType<TardisDecorBlockEntity> TARDIS_DECOR_BLOCK_ENTITY = register(
            "tardis_decor",
            DWMBlockEntities::createDecor,
            DWMBlocks.TARDIS_GLOBE,
            DWMBlocks.TARDIS_COMPACT_SCANNER,
            DWMBlocks.TARDIS_FULL_SCANNER);

    public static final BlockEntityType<ChalkboardBlockEntity> CHALKBOARD_BLOCK_ENTITY = register(
            "toyota_chalkboard",
            ChalkboardBlockEntity::new,
            DWMBlocks.TOYOTA_CHALKBOARD,
            DWMBlocks.TOYOTA_CHALKBOARD_EASEL);

    public static final BlockEntityType<TimeRotorCrownBlockEntity> TIME_ROTOR_CROWN_BLOCK_ENTITY =
            register("time_rotor_crown", TimeRotorCrownBlockEntity::new, DWMBlocks.TIME_ROTOR_CROWN);

    public static final BlockEntityType<TimeRotorColumnBlockEntity> TIME_ROTOR_COLUMN_BLOCK_ENTITY =
            register("time_rotor_column", TimeRotorColumnBlockEntity::new, DWMBlocks.TIME_ROTOR_COLUMN);

    public static void initialize() {
    }

    /**
     * Monitors keep the shared {@code dwm:tardis_decor} id (saves and the console-room template
     * store it) but get their own block entity class.
     */
    private static TardisDecorBlockEntity createDecor(BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof TardisMonitorBlock) {
            return new TardisMonitorBlockEntity(pos, state);
        }
        return new TardisDecorBlockEntity(pos, state);
    }

    private static <T extends BlockEntity> BlockEntityType<T> register(
            String name,
            FabricBlockEntityTypeBuilder.Factory<? extends T> entityFactory,
            Block... blocks
    ) {
        Identifier id = Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, name);
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, FabricBlockEntityTypeBuilder.<T>create(entityFactory, blocks).build());
    }
}

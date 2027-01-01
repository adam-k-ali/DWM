package com.adamkali.dwm.world;

import com.adamkali.dwm.block.DWMBlocks;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.SpawnTargetPoint;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public final class DWMChunkGeneratorSettingsBootstrap {
    private DWMChunkGeneratorSettingsBootstrap() {
    }

    public static void bootstrap(BootstrapContext<NoiseGeneratorSettings> registerable) {
        registerable.register(
                DWMChunkGeneratorSettings.GALLIFREY,
                overworldLike(registerable, DWMBlocks.GALLIFREY_STONE.defaultBlockState(), DWMMaterialRules.GALLIFREY)
        );
        registerable.register(
                DWMChunkGeneratorSettings.SKARO,
                overworldLike(registerable, Blocks.STONE.defaultBlockState(), DWMMaterialRules.SKARO)
        );
        registerable.register(
                DWMChunkGeneratorSettings.MONDAS,
                overworldLike(registerable, Blocks.STONE.defaultBlockState(), DWMMaterialRules.MONDAS)
        );
    }

    /** Vanilla-overworld terrain (same router, aquifers and spawn target) with a DWM block and material rule. */
    private static NoiseGeneratorSettings overworldLike(
            BootstrapContext<NoiseGeneratorSettings> context,
            BlockState defaultBlock,
            ResourceKey<MaterialRule> materialRule
    ) {
        HolderGetter<DensityFunction> functions = context.lookup(Registries.DENSITY_FUNCTION);
        HolderGetter<NormalNoise> noises = context.lookup(Registries.NOISE);
        var functionNames = NoiseRouterData.OVERWORLD_FUNCTIONS;

        Holder<DensityFunction> weirdness = functions.getOrThrow(NoiseRouterData.RIDGES);
        List<SpawnTargetPoint> spawnTarget =
                new OverworldBiomeBuilder().spawnTarget(functionNames.map(functions::getOrThrow), weirdness);
        NoiseRouter router = NoiseRouterData.overworld(functions, functionNames);

        return new NoiseGeneratorSettings(
                NoiseSettings.create(-64, 384),
                defaultBlock,
                Blocks.WATER.defaultBlockState(),
                router,
                context.lookup(Registries.MATERIAL_RULE).getOrThrow(materialRule),
                spawnTarget,
                63,
                false,
                Optional.of(NoiseRouterData.overworldAquifers(functions, noises, functionNames)),
                false,
                new NoiseGeneratorSettings.DebugFunctions(List.of())
        );
    }
}

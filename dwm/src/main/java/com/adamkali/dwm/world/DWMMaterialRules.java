package com.adamkali.dwm.world;

import com.adamkali.dwm.DWMReference;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;

/**
 * DWM's dimension material rules. In 26.3 surface rules are part of a registered {@link MaterialRule}
 * that noise settings reference by holder, so each dimension's Java-built surface rule is registered here.
 */
public final class DWMMaterialRules {
    public static final ResourceKey<MaterialRule> GALLIFREY = key("gallifrey");
    public static final ResourceKey<MaterialRule> SKARO = key("skaro");
    public static final ResourceKey<MaterialRule> MONDAS = key("mondas");

    private static final ResourceKey<MaterialRule> VANILLA_COPPER_VEIN =
            ResourceKey.create(Registries.MATERIAL_RULE, Identifier.withDefaultNamespace("overworld/copper_ore_vein"));
    private static final ResourceKey<MaterialRule> VANILLA_IRON_VEIN =
            ResourceKey.create(Registries.MATERIAL_RULE, Identifier.withDefaultNamespace("overworld/iron_ore_vein"));

    private DWMMaterialRules() {
    }

    public static void bootstrap(BootstrapContext<MaterialRule> context) {
        var biomes = context.lookup(Registries.BIOME);
        HolderGetter<MaterialRule> rules = context.lookup(Registries.MATERIAL_RULE);
        context.register(GALLIFREY, withOreVeins(rules, GallifreySurfaceRules.create(biomes)));
        context.register(SKARO, withOreVeins(rules, SkaroSurfaceRules.create(biomes)));
        context.register(MONDAS, withOreVeins(rules, MondasSurfaceRules.create(biomes)));
    }

    /** Keeps vanilla's copper and iron ore veins, which the pre-26.3 settings enabled for every DWM dimension. */
    private static MaterialRule withOreVeins(HolderGetter<MaterialRule> rules, MaterialRule surface) {
        return MaterialRules.sequence(
                MaterialRules.getRule(rules, VANILLA_COPPER_VEIN),
                MaterialRules.getRule(rules, VANILLA_IRON_VEIN),
                surface
        );
    }

    private static ResourceKey<MaterialRule> key(String path) {
        return ResourceKey.create(Registries.MATERIAL_RULE, Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, path));
    }
}

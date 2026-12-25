package com.adamkali.dwm.world;

import com.adamkali.dwm.DWMReference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public final class DWMBiomeTags {
    public static final TagKey<Biome> IS_GALLIFREY = TagKey.create(
            Registries.BIOME,
            Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "is_gallifrey")
    );
    public static final TagKey<Biome> IS_SKARO = TagKey.create(
            Registries.BIOME,
            Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "is_skaro")
    );

    /** All four Mondas biomes, including the underground Thermal Caverns. */
    public static final TagKey<Biome> IS_MONDAS = TagKey.create(
            Registries.BIOME,
            Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "is_mondas")
    );
    /** The three Mondas biomes a TARDIS can land in; feeds the biome dial. */
    public static final TagKey<Biome> IS_MONDAS_SURFACE = TagKey.create(
            Registries.BIOME,
            Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "is_mondas_surface")
    );

    private DWMBiomeTags() {
    }
}

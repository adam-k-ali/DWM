package com.adamkali.dwm.datagen;

import com.adamkali.dwm.entity.DWMEntityTypeTags;
import com.adamkali.dwm.entity.DWMEntityTypes;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import java.util.concurrent.CompletableFuture;

public class DWMEntityTagProvider extends FabricTagsProvider.EntityTypeTagsProvider {
    public DWMEntityTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        builder(EntityTypeTags.FALL_DAMAGE_IMMUNE)
                .add(key(DWMEntityTypes.FLUTTERWING))
                .add(key(DWMEntityTypes.LANTERNMOTH))
                .add(key(DWMEntityTypes.DALEK))
                .add(key(DWMEntityTypes.PARADIGM_DALEK))
                .add(key(DWMEntityTypes.WEEPING_ANGEL));
        builder(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)
                .add(key(DWMEntityTypes.FROSTBACK));
        builder(DWMEntityTypeTags.THAL_FEARS)
                .add(key(DWMEntityTypes.DALEK))
                .add(key(DWMEntityTypes.PARADIGM_DALEK))
                .add(key(DWMEntityTypes.DALEK_MUTANT));
        builder(DWMEntityTypeTags.CYBERMEN)
                .add(key(DWMEntityTypes.CYBERMONDAN))
                .add(key(DWMEntityTypes.CYBUS_CYBERMAN))
                .add(key(DWMEntityTypes.CYBERMASTER))
                .add(key(DWMEntityTypes.WEAPONS_GRADE_CYBERMAN));
    }

    private static net.minecraft.resources.ResourceKey<EntityType<?>> key(EntityType<?> type) {
        return type.builtInRegistryHolder().key();
    }
}

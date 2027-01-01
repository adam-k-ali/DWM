package com.adamkali.dwm.datagen;

import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.item.DWMItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricEntityLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator;
import java.util.concurrent.CompletableFuture;

public class DWMEntityLootTableProvider extends FabricEntityLootSubProvider {
    public DWMEntityLootTableProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    public void generate() {
        add(
                DWMEntityTypes.BROAKIR,
                LootTable.lootTable().withPool(
                        LootPool.lootPool()
                                .setRolls(ContextIntProviders.exactly(1))
                                .add(LootItem.lootTableItem(Items.LEATHER)
                                        .apply(SetItemCountFunction.setCount(Holder.direct(new UniformGenerator(ContextIntProviders.exactly(0), ContextIntProviders.exactly(2)))))
                                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                                this.enchantments,
                                                Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.floats.UniformGenerator(ContextFloatProviders.exactly(0.0F), ContextFloatProviders.exactly(1.0F)))
                                        )))
                )
        );
        add(DWMEntityTypes.FLUTTERWING, LootTable.lootTable());
        add(
                DWMEntityTypes.FROSTBACK,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ContextIntProviders.exactly(1))
                                .add(LootItem.lootTableItem(Items.MUTTON)
                                        .apply(SetItemCountFunction.setCount(Holder.direct(new UniformGenerator(ContextIntProviders.exactly(1), ContextIntProviders.exactly(3)))))
                                        .apply(SmeltItemFunction.smelted().when(this.shouldSmeltLoot()))
                                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                                this.enchantments,
                                                Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.floats.UniformGenerator(ContextFloatProviders.exactly(0.0F), ContextFloatProviders.exactly(1.0F)))
                                        ))))
                        .withPool(LootPool.lootPool()
                                .setRolls(ContextIntProviders.exactly(1))
                                .add(LootItem.lootTableItem(Items.LEATHER)
                                        .apply(SetItemCountFunction.setCount(Holder.direct(new UniformGenerator(ContextIntProviders.exactly(0), ContextIntProviders.exactly(2)))))
                                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                                this.enchantments,
                                                Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.floats.UniformGenerator(ContextFloatProviders.exactly(0.0F), ContextFloatProviders.exactly(1.0F)))
                                        ))))
        );
        add(DWMEntityTypes.LANTERNMOTH, LootTable.lootTable());
        add(DWMEntityTypes.TIME_LORD, LootTable.lootTable());
        add(DWMEntityTypes.THAL, LootTable.lootTable());
        add(DWMEntityTypes.MONDASIAN, LootTable.lootTable());
        add(DWMEntityTypes.WEEPING_ANGEL, LootTable.lootTable());
        add(DWMEntityTypes.DALEK, LootTable.lootTable());
        add(DWMEntityTypes.PARADIGM_DALEK, LootTable.lootTable());
        add(DWMEntityTypes.DALEK_MUTANT, LootTable.lootTable());
        add(
                DWMEntityTypes.CYBERMONDAN,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ContextIntProviders.exactly(1))
                                .add(LootItem.lootTableItem(DWMItems.STEEL_SCRAP)
                                        .apply(SetItemCountFunction.setCount(Holder.direct(new UniformGenerator(ContextIntProviders.exactly(0), ContextIntProviders.exactly(2)))))
                                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                                this.enchantments,
                                                Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.floats.UniformGenerator(ContextFloatProviders.exactly(0.0F), ContextFloatProviders.exactly(1.0F)))
                                        ))))
                        .withPool(LootPool.lootPool()
                                .setRolls(ContextIntProviders.exactly(1))
                                .add(LootItem.lootTableItem(DWMItems.CYBER_COMPONENT))
                                .when(LootItemKilledByPlayerCondition.killedByPlayer())
                                .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
                                        this.enchantments, 0.15F, 0.05F)))
        );
        add(DWMEntityTypes.CYBUS_CYBERMAN, LootTable.lootTable());
        add(DWMEntityTypes.CYBERMASTER, LootTable.lootTable());
        add(DWMEntityTypes.WEAPONS_GRADE_CYBERMAN, LootTable.lootTable());
        add(
                DWMEntityTypes.MEWING_DOG,
                LootTable.lootTable().withPool(
                        LootPool.lootPool()
                                .setRolls(ContextIntProviders.exactly(1))
                                .add(LootItem.lootTableItem(Items.LEATHER)
                                        .apply(SetItemCountFunction.setCount(Holder.direct(new UniformGenerator(ContextIntProviders.exactly(0), ContextIntProviders.exactly(2)))))
                                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                                this.enchantments,
                                                Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.floats.UniformGenerator(ContextFloatProviders.exactly(0.0F), ContextFloatProviders.exactly(1.0F)))
                                        )))
                )
        );
    }
}

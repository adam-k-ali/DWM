package com.adamkali.dwm.item;


import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.wood.RegisteredWoodFamily;
import com.adamkali.dwm.block.wood.WoodFamilyRegistrar;
import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.item.definition.ItemDefinitions;
import com.adamkali.dwm.tardis.data.model.TardisCircuit;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.equipment.ArmorType;
import java.util.function.Function;

public class DWMItems {

    public static final Item SONIC_SECOND_DOCTOR = register(
            SonicScrewdriverItem::new,
            new Item.Properties().stacksTo(1),
            "sonic_second_doctor");
    public static final Item SONIC_THIRD_DOCTOR = register(
            SonicScrewdriverItem::new,
            new Item.Properties().stacksTo(1),
            "sonic_third_doctor");
    public static final Item SONIC_FOURTH_DOCTOR = register(
            SonicScrewdriverItem::new,
            new Item.Properties().stacksTo(1),
            "sonic_fourth_doctor");
    public static final Item SONIC_FIFTH_DOCTOR = register(
            SonicScrewdriverItem::new,
            new Item.Properties().stacksTo(1),
            "sonic_fifth_doctor");
    public static final Item SONIC_SETTING_SHATTER = register(
            props -> new SonicSettingItem(SonicFieldMode.SHATTER, props),
            "sonic_setting_shatter");
    public static final Item SONIC_SETTING_PRIME = register(
            props -> new SonicSettingItem(SonicFieldMode.PRIME, props),
            "sonic_setting_prime");
    public static final Item SONIC_SETTING_DISRUPT = register(
            props -> new SonicSettingItem(SonicFieldMode.DISRUPT, props),
            "sonic_setting_disrupt");
    public static final Item SONIC_SETTING_SHEAR = register(
            props -> new SonicSettingItem(SonicFieldMode.SHEAR, props),
            "sonic_setting_shear");
    /** Rescue reward: deliberately has no recipe. */
    public static final Item SONIC_SETTING_SURVEY = register(
            props -> new SonicSettingItem(SonicFieldMode.SURVEY, props),
            new Item.Properties().rarity(Rarity.RARE),
            "sonic_setting_survey");
    public static final Item TARDIS_KEY = register(
            TardisKeyItem::new,
            new Item.Properties().stacksTo(1),
            "tardis_key"
    );
    public static final Item STATTENHEIM_REMOTE = register(
            StattenheimRemoteItem::new,
            new Item.Properties().stacksTo(1),
            "stattenheim_remote"
    );
    /** Rescue reward: deliberately has no recipe. */
    public static final Item ARTRON_CELL = register(
            ArtronCellItem::new,
            new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON),
            "artron_cell"
    );
    /** Rescue reward: deliberately has no recipe. */
    public static final Item ARTRON_CAPACITOR = register(
            ArtronCapacitorItem::new,
            new Item.Properties().rarity(Rarity.RARE),
            "artron_capacitor"
    );
    /** Rescue reward: deliberately has no recipe. */
    public static final Item SATCHEL = register(
            SatchelItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
                    .component(DataComponents.CONTAINER, ItemContainerContents.EMPTY),
            "satchel"
    );
    public static final Item LASER_GUN = register(
            LaserGunItem::new,
            new Item.Properties().stacksTo(1),
            "laser_gun"
    );
    public static final Item FIELD_GUIDE = register(
            FieldGuideItem::new,
            new Item.Properties().stacksTo(1),
            "field_guide"
    );

    public static final Item AZBANTIUM = ItemDefinitions.register("azbantium");

    public static final Item STEEL_INGOT = ItemDefinitions.register("steel_ingot");
    public static final Item STEEL_SCRAP = ItemDefinitions.register("steel_scrap");
    public static final Item CYBER_COMPONENT = ItemDefinitions.register("cyber_component");

    public static final Item SILVER_DALEKANIUM_INGOT = ItemDefinitions.register("silver_dalekanium_ingot");
    public static final Item BRONZE_DALEKANIUM_INGOT = ItemDefinitions.register("bronze_dalekanium_ingot");

    public static final Item ZEITON_CRYSTALS = ItemDefinitions.register("zeiton_crystals");
    public static final Item ZEITON_POWDER = ItemDefinitions.register("zeiton_powder");
    public static final Item FERRITE_POWDER = ItemDefinitions.register("ferrite_powder");

    public static final Item CIRCUIT_STABILISERS = registerCircuit(TardisCircuit.STABILISERS, "circuit_stabilisers");
    public static final Item CIRCUIT_WAYPOINTS = registerCircuit(TardisCircuit.WAYPOINTS, "circuit_waypoints");
    public static final Item CIRCUIT_FAST_RETURN = registerCircuit(TardisCircuit.FAST_RETURN, "circuit_fast_return");
    public static final Item CIRCUIT_COORDINATE_LOCKS = registerCircuit(TardisCircuit.COORDINATE_LOCKS, "circuit_coordinate_locks");
    public static final Item CIRCUIT_PLANET_LOCATOR = registerCircuit(TardisCircuit.PLANET_LOCATOR, "circuit_planet_locator");
    public static final Item CIRCUIT_TELEPATHIC = registerCircuit(TardisCircuit.TELEPATHIC, "circuit_telepathic");
    public static final Item CIRCUIT_CLOAK = registerCircuit(TardisCircuit.CLOAK, "circuit_cloak");
    public static final Item CIRCUIT_CHAMELEON = registerCircuit(TardisCircuit.CHAMELEON, "circuit_chameleon");
    public static final Item CIRCUIT_REMOTE_SUMMON = registerCircuit(TardisCircuit.REMOTE_SUMMON, "circuit_remote_summon");
    public static final Item CIRCUIT_PLAYER_LOCATOR = registerCircuit(TardisCircuit.PLAYER_LOCATOR, "circuit_player_locator");

    public static final Item STEEL_SWORD = ItemDefinitions.register("steel_sword");
    public static final Item STEEL_SHOVEL = ItemDefinitions.register("steel_shovel");
    public static final Item STEEL_PICKAXE = ItemDefinitions.register("steel_pickaxe");
    public static final Item STEEL_AXE = ItemDefinitions.register("steel_axe");
    public static final Item STEEL_HOE = ItemDefinitions.register("steel_hoe");

    public static final Item SILVER_DALEKANIUM_SWORD = ItemDefinitions.register("silver_dalekanium_sword");
    public static final Item SILVER_DALEKANIUM_SHOVEL = ItemDefinitions.register("silver_dalekanium_shovel");
    public static final Item SILVER_DALEKANIUM_PICKAXE = ItemDefinitions.register("silver_dalekanium_pickaxe");
    public static final Item SILVER_DALEKANIUM_AXE = ItemDefinitions.register("silver_dalekanium_axe");
    public static final Item SILVER_DALEKANIUM_HOE = ItemDefinitions.register("silver_dalekanium_hoe");

    public static final Item BRONZE_DALEKANIUM_SWORD = ItemDefinitions.register("bronze_dalekanium_sword");
    public static final Item BRONZE_DALEKANIUM_SHOVEL = ItemDefinitions.register("bronze_dalekanium_shovel");
    public static final Item BRONZE_DALEKANIUM_PICKAXE = ItemDefinitions.register("bronze_dalekanium_pickaxe");
    public static final Item BRONZE_DALEKANIUM_AXE = ItemDefinitions.register("bronze_dalekanium_axe");
    public static final Item BRONZE_DALEKANIUM_HOE = ItemDefinitions.register("bronze_dalekanium_hoe");

    public static final Item AZBANTIUM_SWORD = ItemDefinitions.register("azbantium_sword");
    public static final Item AZBANTIUM_SHOVEL = ItemDefinitions.register("azbantium_shovel");
    public static final Item AZBANTIUM_PICKAXE = ItemDefinitions.register("azbantium_pickaxe");
    public static final Item AZBANTIUM_AXE = ItemDefinitions.register("azbantium_axe");
    public static final Item AZBANTIUM_HOE = ItemDefinitions.register("azbantium_hoe");

    public static final Item AZBANTIUM_HELMET = ItemDefinitions.register("azbantium_helmet");
    public static final Item AZBANTIUM_CHESTPLATE = ItemDefinitions.register("azbantium_chestplate");
    public static final Item AZBANTIUM_LEGGINGS = ItemDefinitions.register("azbantium_leggings");
    public static final Item AZBANTIUM_BOOTS = ItemDefinitions.register("azbantium_boots");

    public static final Item EVA_SUIT_HELMET = register(
            Item::new,
            new Item.Properties()
                    .humanoidArmor(DWMArmorMaterials.EVA_SUIT, ArmorType.HELMET)
                    .component(DataComponents.EQUIPPABLE, DWMArmorMaterials.evaSuitHelmet()),
            "eva_suit_helmet"
    );
    public static final Item EVA_SUIT_CHESTPLATE = ItemDefinitions.register("eva_suit_chestplate");
    public static final Item EVA_SUIT_LEGGINGS = ItemDefinitions.register("eva_suit_leggings");
    public static final Item EVA_SUIT_BOOTS = ItemDefinitions.register("eva_suit_boots");
    public static final Item RADIATION_METER = register(
            RadiationMeterItem::new,
            new Item.Properties().stacksTo(1),
            "radiation_meter"
    );

    public static Item ASH_SIGN;
    public static Item ASH_HANGING_SIGN;
    public static Item ASH_BOAT;
    public static Item DARK_ASH_SIGN;
    public static Item DARK_ASH_HANGING_SIGN;
    public static Item DARK_ASH_BOAT;
    public static Item CARDINAL_SIGN;
    public static Item CARDINAL_HANGING_SIGN;
    public static Item CARDINAL_BOAT;
    public static Item FROSTWOOD_SIGN;
    public static Item FROSTWOOD_HANGING_SIGN;
    public static Item FROSTWOOD_BOAT;
    public static Item BROAKIR_SPAWN_EGG;
    public static Item FLUTTERWING_SPAWN_EGG;
    public static Item MEWING_DOG_SPAWN_EGG;
    public static Item FROSTBACK_SPAWN_EGG;
    public static Item LANTERNMOTH_SPAWN_EGG;
    public static Item TIME_LORD_SPAWN_EGG;
    public static Item THAL_SPAWN_EGG;
    public static Item MONDASIAN_SPAWN_EGG;
    public static Item WEEPING_ANGEL_SPAWN_EGG;
    public static Item DALEK_SPAWN_EGG;
    public static Item PARADIGM_DALEK_SPAWN_EGG;
    public static Item DALEK_MUTANT_SPAWN_EGG;
    public static Item CYBERMONDAN_SPAWN_EGG;
    public static Item CYBUS_CYBERMAN_SPAWN_EGG;
    public static Item CYBERMASTER_SPAWN_EGG;
    public static Item WEAPONS_GRADE_CYBERMAN_SPAWN_EGG;

    public static void initialize() {
        ItemDefinitions.registerUnclaimed();
        for (RegisteredWoodFamily family : DWMBlocks.WOOD_FAMILIES) {
            WoodFamilyRegistrar.registerItems(family);
        }

        ASH_SIGN = DWMBlocks.ASH.signItem();
        ASH_HANGING_SIGN = DWMBlocks.ASH.hangingSignItem();
        ASH_BOAT = DWMBlocks.ASH.boatItem();
        DARK_ASH_SIGN = DWMBlocks.DARK_ASH.signItem();
        DARK_ASH_HANGING_SIGN = DWMBlocks.DARK_ASH.hangingSignItem();
        DARK_ASH_BOAT = DWMBlocks.DARK_ASH.boatItem();
        CARDINAL_SIGN = DWMBlocks.CARDINAL.signItem();
        CARDINAL_HANGING_SIGN = DWMBlocks.CARDINAL.hangingSignItem();
        CARDINAL_BOAT = DWMBlocks.CARDINAL.boatItem();
        FROSTWOOD_SIGN = DWMBlocks.FROSTWOOD.signItem();
        FROSTWOOD_HANGING_SIGN = DWMBlocks.FROSTWOOD.hangingSignItem();
        FROSTWOOD_BOAT = DWMBlocks.FROSTWOOD.boatItem();

        BROAKIR_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.BROAKIR),
                "broakir_spawn_egg"
        );
        FLUTTERWING_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.FLUTTERWING),
                "flutterwing_spawn_egg"
        );
        MEWING_DOG_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.MEWING_DOG),
                "mewing_dog_spawn_egg"
        );
        FROSTBACK_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.FROSTBACK),
                "frostback_spawn_egg"
        );
        LANTERNMOTH_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.LANTERNMOTH),
                "lanternmoth_spawn_egg"
        );
        TIME_LORD_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.TIME_LORD),
                "time_lord_spawn_egg"
        );
        THAL_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.THAL),
                "thal_spawn_egg"
        );
        MONDASIAN_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.MONDASIAN),
                "mondasian_spawn_egg"
        );
        WEEPING_ANGEL_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.WEEPING_ANGEL),
                "weeping_angel_spawn_egg"
        );
        DALEK_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.DALEK),
                "dalek_spawn_egg"
        );
        PARADIGM_DALEK_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.PARADIGM_DALEK),
                "paradigm_dalek_spawn_egg"
        );
        DALEK_MUTANT_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.DALEK_MUTANT),
                "dalek_mutant_spawn_egg"
        );
        CYBERMONDAN_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.CYBERMONDAN),
                "cybermondan_spawn_egg"
        );
        CYBUS_CYBERMAN_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.CYBUS_CYBERMAN),
                "cybus_cyberman_spawn_egg"
        );
        CYBERMASTER_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.CYBERMASTER),
                "cybermaster_spawn_egg"
        );
        WEAPONS_GRADE_CYBERMAN_SPAWN_EGG = register(
                SpawnEggItem::new,
                new Item.Properties().spawnEgg(DWMEntityTypes.WEAPONS_GRADE_CYBERMAN),
                "weapons_grade_cyberman_spawn_egg"
        );

        CreativeModeTabEvents.modifyOutputEvent(DWMCreativeTabs.INGREDIENTS).register(content -> {
            content.accept(AZBANTIUM);
            content.accept(STEEL_INGOT);
            content.accept(STEEL_SCRAP);
            content.accept(CYBER_COMPONENT);
            content.accept(SILVER_DALEKANIUM_INGOT);
            content.accept(BRONZE_DALEKANIUM_INGOT);
            content.accept(ZEITON_CRYSTALS);
            content.accept(ZEITON_POWDER);
            content.accept(FERRITE_POWDER);
        });

        CreativeModeTabEvents.modifyOutputEvent(DWMCreativeTabs.TOOLS_AND_UTILITIES).register(content -> {
            content.accept(SONIC_SECOND_DOCTOR);
            content.accept(SONIC_THIRD_DOCTOR);
            content.accept(SONIC_FOURTH_DOCTOR);
            content.accept(SONIC_FIFTH_DOCTOR);
            content.accept(SONIC_SETTING_SHATTER);
            content.accept(SONIC_SETTING_PRIME);
            content.accept(SONIC_SETTING_DISRUPT);
            content.accept(SONIC_SETTING_SHEAR);
            content.accept(SONIC_SETTING_SURVEY);
            content.accept(TARDIS_KEY);
            content.accept(STATTENHEIM_REMOTE);
            content.accept(RADIATION_METER);
            content.accept(SATCHEL);
            content.accept(ARTRON_CELL);
            content.accept(ARTRON_CAPACITOR);
            content.accept(CIRCUIT_STABILISERS);
            content.accept(CIRCUIT_WAYPOINTS);
            content.accept(CIRCUIT_FAST_RETURN);
            content.accept(CIRCUIT_COORDINATE_LOCKS);
            content.accept(CIRCUIT_PLANET_LOCATOR);
            content.accept(CIRCUIT_TELEPATHIC);
            content.accept(CIRCUIT_CLOAK);
            content.accept(CIRCUIT_CHAMELEON);
            content.accept(CIRCUIT_REMOTE_SUMMON);
            content.accept(CIRCUIT_PLAYER_LOCATOR);
            content.accept(STEEL_SHOVEL);
            content.accept(STEEL_PICKAXE);
            content.accept(STEEL_AXE);
            content.accept(STEEL_HOE);
            content.accept(SILVER_DALEKANIUM_SHOVEL);
            content.accept(SILVER_DALEKANIUM_PICKAXE);
            content.accept(SILVER_DALEKANIUM_AXE);
            content.accept(SILVER_DALEKANIUM_HOE);
            content.accept(BRONZE_DALEKANIUM_SHOVEL);
            content.accept(BRONZE_DALEKANIUM_PICKAXE);
            content.accept(BRONZE_DALEKANIUM_AXE);
            content.accept(BRONZE_DALEKANIUM_HOE);
            content.accept(AZBANTIUM_SHOVEL);
            content.accept(AZBANTIUM_PICKAXE);
            content.accept(AZBANTIUM_AXE);
            content.accept(AZBANTIUM_HOE);
            for (RegisteredWoodFamily family : DWMBlocks.WOOD_FAMILIES) {
                content.accept(family.boatItem());
            }
        });

        CreativeModeTabEvents.modifyOutputEvent(DWMCreativeTabs.COMBAT).register(content -> {
            content.accept(LASER_GUN);
            content.accept(STEEL_SWORD);
            content.accept(SILVER_DALEKANIUM_SWORD);
            content.accept(BRONZE_DALEKANIUM_SWORD);
            content.accept(AZBANTIUM_SWORD);
            content.accept(AZBANTIUM_HELMET);
            content.accept(AZBANTIUM_CHESTPLATE);
            content.accept(AZBANTIUM_LEGGINGS);
            content.accept(AZBANTIUM_BOOTS);
            content.accept(EVA_SUIT_HELMET);
            content.accept(EVA_SUIT_CHESTPLATE);
            content.accept(EVA_SUIT_LEGGINGS);
            content.accept(EVA_SUIT_BOOTS);
        });

        CreativeModeTabEvents.modifyOutputEvent(DWMCreativeTabs.FUNCTIONAL_BLOCKS).register(content -> {
            for (RegisteredWoodFamily family : DWMBlocks.WOOD_FAMILIES) {
                content.accept(family.signItem());
                content.accept(family.hangingSignItem());
            }
        });

        CreativeModeTabEvents.modifyOutputEvent(DWMCreativeTabs.SPAWN_EGGS).register(content -> {
            content.accept(BROAKIR_SPAWN_EGG);
            content.accept(FLUTTERWING_SPAWN_EGG);
            content.accept(MEWING_DOG_SPAWN_EGG);
            content.accept(FROSTBACK_SPAWN_EGG);
            content.accept(LANTERNMOTH_SPAWN_EGG);
            content.accept(TIME_LORD_SPAWN_EGG);
            content.accept(THAL_SPAWN_EGG);
            content.accept(MONDASIAN_SPAWN_EGG);
            content.accept(WEEPING_ANGEL_SPAWN_EGG);
            content.accept(DALEK_SPAWN_EGG);
            content.accept(PARADIGM_DALEK_SPAWN_EGG);
            content.accept(DALEK_MUTANT_SPAWN_EGG);
            content.accept(CYBERMONDAN_SPAWN_EGG);
            content.accept(CYBUS_CYBERMAN_SPAWN_EGG);
            content.accept(CYBERMASTER_SPAWN_EGG);
            content.accept(WEAPONS_GRADE_CYBERMAN_SPAWN_EGG);
        });
    }

    private static Item registerCircuit(TardisCircuit circuit, String id) {
        return register(
                props -> new ConsoleCircuitItem(circuit, props),
                new Item.Properties().stacksTo(16),
                id
        );
    }

    public static final Item ASHWHEAT_SEEDS = register(
            props -> new net.minecraft.world.item.BlockItem(DWMBlocks.ASHWHEAT, props),
            new Item.Properties().useItemDescriptionPrefix(),
            "ashwheat_seeds");

    /** Eaten or replanted, like a carrot. */
    public static final Item HEATROOT = register(
            props -> new net.minecraft.world.item.BlockItem(DWMBlocks.HEATROOT, props),
            new Item.Properties().food(net.minecraft.world.food.Foods.CARROT).useItemDescriptionPrefix(),
            "heatroot");

    public static Item register(Function<Item.Properties, Item> item, String id) {
        return register(item, new Item.Properties(), id);
    }

    public static Item register(Function<Item.Properties, Item> factory, Item.Properties settings, String id) {
        Identifier itemID = Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, id);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, itemID);
        Item item = factory.apply(settings.setId(itemKey));

        return Registry.register(BuiltInRegistries.ITEM, itemID, item);
    }
}

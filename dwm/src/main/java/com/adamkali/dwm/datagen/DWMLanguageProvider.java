package com.adamkali.dwm.datagen;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.chalkboard.ChalkboardServer;
import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.item.DWMItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import java.util.concurrent.CompletableFuture;

public class DWMLanguageProvider extends FabricLanguageProvider {
    public DWMLanguageProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder translationBuilder) {
        addItems(translationBuilder);
        addBuildingBlocks(translationBuilder);
        addGallifreyStoneFamily(translationBuilder);
        addOrangeSandFamily(translationBuilder);
        addMondasGround(translationBuilder);
        addPetrifiedFamily(translationBuilder);
        addCitadelFamily(translationBuilder);
        addGallifreyPlants(translationBuilder);
        addMondasPlants(translationBuilder);
        addAzbantiumSet(translationBuilder);
        addSteelSet(translationBuilder);
        addDalekaniumSet(translationBuilder);
        addZeitonSet(translationBuilder);
        addGallifreyVanillaOres(translationBuilder);
        for (var family : DWMBlocks.WOOD_FAMILIES) {
            WoodFamilyDatagen.addTranslations(new WoodFamilyDatagen.LangSink() {
                @Override
                public void addBlockAndItem(net.minecraft.world.level.block.Block block, String name) {
                    DWMLanguageProvider.addBlockAndItem(translationBuilder, block, name);
                }

                @Override
                public void add(net.minecraft.world.level.block.Block block, String name) {
                    translationBuilder.add(block, name);
                }

                @Override
                public void add(net.minecraft.world.item.Item item, String name) {
                    translationBuilder.add(item, name);
                }

                @Override
                public void add(net.minecraft.world.entity.EntityType<?> type, String name) {
                    translationBuilder.add(type, name);
                }
            }, family);
        }
        addFieldGuide(translationBuilder);
        addMisc(translationBuilder);
    }

    private static void addFieldGuide(TranslationBuilder t) {
        t.add("dwm.guide.title", "DWM Field Guide");
        t.add("dwm.guide.index.header", "Contents");
        t.add("dwm.guide.open_button", "Open Field Guide");
        t.add("dwm.guide.item.tooltip", "Use to open the DWM Field Guide. Press G if you lose this book.");
        t.add("dwm.guide.modmenu.needs_world", "Load a world to open the Field Guide");
        t.add("dwm.config.open_button", "Configuration");
        t.add("key.dwm.field_guide", "Open Field Guide");
        t.add("key.category.dwm.dwm", "Doctor Who Mod");
        t.add("dwm.guide.recipe.crafting", "Crafting");
        t.add("dwm.guide.recipe.smelting", "Smelting");
        t.add("dwm.guide.recipe.stonecutting", "Stonecutting");
        t.add("dwm.guide.recipe.unavailable", "Recipe unavailable in this world.");
        t.add("dwm.guide.recipe.path.vanilla", "Vanilla");
        t.add("dwm.guide.recipe.path.zeiton", "Zeiton");
        t.add("dwm.guide.pattern.all_colours", "Colour variants use this pattern; swap the white ingredients.");
        t.add("dwm.guide.page.previous", "Previous Page");
        t.add("dwm.guide.page.next", "Next Page");
        t.add("dwm.guide.back_to", "‹ %s");
        t.add("dwm.guide.continue", "Continue reading");
        t.add("dwm.guide.progress", "%s / %s");
        t.add("dwm.guide.progress.total", "%s / %s read");
        t.add("dwm.guide.search", "Search topics");
        t.add("dwm.guide.search.results", "Results");
        t.add("dwm.guide.search.none", "No topics match.");
        t.add("dwm.guide.search.more", "+%s more");
        t.add("dwm.guide.see_also", "See also");
        t.add("dwm.guide.recipe.shaped", "Shaped");
        t.add("dwm.guide.recipe.shapeless", "Shapeless");
        t.add("dwm.guide.recipe.ingredients", "Ingredients");
        t.add("dwm.guide.recipe.have", "Have");
        t.add("dwm.guide.recipe.view", "Click to view recipe");
        t.add("dwm.guide.recipe.back", "‹ Back");
        t.add("dwm.guide.recipe.pin", "Pin to HUD");
        t.add("dwm.guide.recipe.unpin", "Unpin from HUD");

        t.add("dwm.guide.chapter.quick_start", "Quick Start");
        t.add("dwm.guide.page.find_tardis.title", "Find a TARDIS");
        t.add("dwm.guide.page.find_tardis.body",
                "TARDIS exteriors appear in the world as police boxes. Explore until you spot one, then walk up to the doors.");
        t.add("dwm.guide.page.claim_tardis.title", "Claim Your TARDIS");
        t.add("dwm.guide.page.claim_tardis.body",
                "Open the doors and step inside. The interior belongs to you once you enter — no extra item required.");
        t.add("dwm.guide.page.first_hop.title", "First Hop");
        t.add("dwm.guide.page.first_hop.body",
                "Use the console to pick a destination and take a short same-world flight. Watch the scanner and wait for landing before leaving.");
        t.add("dwm.guide.page.bind_key.title", "Bind a Key");
        t.add("dwm.guide.page.bind_key.body",
                "Craft a TARDIS key and use it on your ship to bind it. Bound keys recall that TARDIS from the Stattenheim remote.");

        t.add("dwm.guide.chapter.sonic", "Sonic Toolkit");
        t.add("dwm.guide.page.craft_sonic.title", "Craft a Sonic");
        t.add("dwm.guide.page.craft_sonic.body",
                "The Third Doctor sonic is the base recipe. Craft one from iron, a redstone torch, and a glass pane, then explore doctor variants.");
        t.add("dwm.guide.page.doctor_variants.title", "Doctor Variants");
        t.add("dwm.guide.page.doctor_variants.body",
                "Combine the Third Doctor sonic with themed materials to unlock other Doctors' casings. Each variant keeps the same interactions.");
        t.add("dwm.guide.page.use_sonic.title", "Using the Sonic");
        t.add("dwm.guide.page.use_sonic.body",
                "Sneak-use the sonic in the air to open the field-mode carousel. Scroll or press the arrow keys to move the highlight, then release sneak to select. While you hold a sonic, a compact indicator in the corner shows the active setting.");
        t.add("dwm.guide.page.field_settings.title", "Field Settings");
        t.add("dwm.guide.page.field_settings.body",
                "Shatter, Prime, Disrupt, and Shear are craftable setting items. Hold a setting in one hand and a sonic in the other, then use the setting to install it. Open is unlocked when you craft the sonic.");
        t.add("dwm.guide.page.tardis_settings.title", "TARDIS Settings");
        t.add("dwm.guide.page.tardis_settings.body",
                "Use your sonic on your TARDIS exterior, interior doors, or console to pair it. Pairing unlocks Seal, Scan, and Ping — there are no extra setting crafts. Seal locks or unlocks your own closed doors from the field (companions still need a bound key). Scan is a pocket readout of the linked exterior and ship status. Ping locates your cloaked shell within 32 blocks; the Stattenheim remote relocates it.");

        t.add("dwm.guide.chapter.circuits", "Console Circuits");
        t.add("dwm.guide.page.install_circuits.title", "Fitting a Circuit");
        t.add("dwm.guide.page.install_circuits.body",
                "Use a circuit item on its matching console control. Only the owner can install. Coordinate locks accept any of the X, Y, or Z toggles. Remote summon has no console control — hold a Stattenheim remote in the other hand and use the circuit. Found Type 40s start unfinished; claiming does not repair them. Fit circuits in any order.");
        t.add("dwm.guide.page.landing_kit.title", "Landing Kit");
        t.add("dwm.guide.page.landing_kit.body",
                "Cheap Overworld crafts from ferrite powder: stabilisers, waypoints, fast return, and coordinate locks. No Zeiton required.");
        t.add("dwm.guide.page.planet_locator_circuit.title", "Planet Locator");
        t.add("dwm.guide.page.planet_locator_circuit.body",
                "Ferrite and an ender pearl. This is the dimensional relay — other-world travel stays gated until it is fitted. Zeiton is not required to leave the Overworld.");
        t.add("dwm.guide.page.late_circuits.title", "Late Circuits");
        t.add("dwm.guide.page.late_circuits.body",
                "Telepathic, cloak, chameleon, remote summon, and player locator. Each has a ferrite-plus-vanilla recipe, or a cheaper ferrite-plus-Zeiton alternative. Player locator is last and most expensive.");

        t.add("dwm.guide.chapter.console_room", "Console Room Builder");
        t.add("dwm.guide.page.chronoplasm.title", "Chronoplasm Powder");
        t.add("dwm.guide.page.chronoplasm.body",
                "Chronoplasm powder is the base interior material. Craft white powder first, then dye copies for coloured panels.");
        t.add("dwm.guide.page.tardis_wall.title", "TARDIS Wall");
        t.add("dwm.guide.page.tardis_wall.body",
                "Smelt chronoplasm powder into TARDIS wall blocks. These form the bulk of console-room surfaces.");
        t.add("dwm.guide.page.roundel.title", "Roundels");
        t.add("dwm.guide.page.roundel.body",
                "Craft pattern A or B from TARDIS wall and chronoplasm. Convert a standard roundel into a big one for doorways and consoles.");
        t.add("dwm.guide.page.interior_props.title", "Interior Props");
        t.add("dwm.guide.page.interior_props.body",
                "Chairs, scanners, vents, and columns craft from white TARDIS wall. Small chairs are sittable with an empty-hand use.");
        t.add("dwm.guide.page.tardis_monitors.title", "TARDIS Monitors");
        t.add("dwm.guide.page.tardis_monitors.body",
                "Scanners placed inside your TARDIS show live ship status: location, destination, systems and the outside atmosphere. Use one with an empty hand to change page; sneak to go back. Anyone aboard can read them.");

        t.add("dwm.guide.chapter.creatures", "Creatures");
        t.add("dwm.guide.page.weeping_angel.title", "Weeping Angels");
        t.add("dwm.guide.page.weeping_angel.body",
                "Hooded stone statues that stalk the deep caves. A statue freezes solid while anything is looking at it, including another statue with its eyes uncovered, and it never moves or attacks in that moment. Look away and it closes in fast. Its touch either hits very hard or throws you to a random safe spot up to a thousand blocks away. Keep it in view, back away, and light your way.");
        t.add("dwm.guide.chapter.skaro", "Skaro Survival");
        t.add("dwm.guide.page.skaro_radiation.title", "Skaro Radiation");
        t.add("dwm.guide.page.skaro_radiation.body",
                "Skaro biomes expose ambient radiation from low on the Thal Plateau to extreme in the Irradiated Wastes and Drammankin Mire. Read it on the console radiation reader, sonic Scan, or a handheld meter before leaving the TARDIS. A full EVA suit blocks ambient damage; leaving Skaro clears exposure with no lingering dose.");
        t.add("dwm.guide.page.radiation_meter.title", "Radiation Meter");
        t.add("dwm.guide.page.radiation_meter.body",
                "Craft a meter from iron, glass, and redstone, then hold it to read the local radiation percentage directly on its colour-coded screen. It reports the same environmental reading as the console and sonic.");
        t.add("dwm.guide.page.eva_suit.title", "EVA Suit");
        t.add("dwm.guide.page.eva_suit.body",
                "Craft all four yellow-wool suit pieces (helmet uses a glass visor). Each correctly worn piece reduces ambient exposure; wearing the complete set prevents Skaro radiation damage.");
    }

    private static void addItems(TranslationBuilder t) {
        addItem(t, DWMItems.SONIC_SECOND_DOCTOR, "Sonic Screwdriver (Second Doctor)");
        addItem(t, DWMItems.SONIC_THIRD_DOCTOR, "Sonic Screwdriver (Third Doctor)");
        addItem(t, DWMItems.SONIC_FOURTH_DOCTOR, "Sonic Screwdriver (Fourth Doctor)");
        addItem(t, DWMItems.SONIC_FIFTH_DOCTOR, "Sonic Screwdriver (Fifth Doctor)");
        addItem(t, DWMItems.SONIC_SETTING_SHATTER, "Shatter Setting");
        addItem(t, DWMItems.SONIC_SETTING_PRIME, "Prime Setting");
        addItem(t, DWMItems.SONIC_SETTING_DISRUPT, "Disrupt Setting");
        addItem(t, DWMItems.SONIC_SETTING_SHEAR, "Shear Setting");
        t.add("dwm.sonic.mode.open", "Open");
        t.add("dwm.sonic.mode.shatter", "Shatter");
        t.add("dwm.sonic.mode.prime", "Prime");
        t.add("dwm.sonic.mode.disrupt", "Disrupt");
        t.add("dwm.sonic.mode.shear", "Shear");
        t.add("dwm.sonic.mode.seal", "Seal");
        t.add("dwm.sonic.mode.scan", "Scan");
        t.add("dwm.sonic.mode.ping", "Ping");
        t.add("dwm.sonic.setting", "Setting: %s");
        t.add("dwm.sonic.wrong_setting", "Wrong setting");
        t.add("dwm.sonic.needs_setting", "Needs %s");
        t.add("dwm.sonic.setting_not_installed", "Setting not installed");
        t.add("dwm.sonic.needs_setting_item", "Needs %s setting");
        t.add("dwm.sonic.wrong_setting_detail", "Wrong setting — Needs %s");
        t.add("dwm.sonic.setting_not_installed_detail", "Setting not installed — Needs %s setting");
        t.add("dwm.sonic.setting_installed", "%s setting installed");
        t.add("dwm.sonic.setting_already_installed", "%s setting already installed");
        t.add("dwm.sonic.tooltip.selected", "▸ %s");
        t.add("dwm.sonic.tooltip.unlocked", "  %s");
        t.add("dwm.sonic.recipe_hint.open", "Unlocked on craft");
        t.add("dwm.sonic.recipe_hint.shatter", "Craft redstone + glass pane, use on the sonic");
        t.add("dwm.sonic.recipe_hint.prime", "Craft redstone + gunpowder, use on the sonic");
        t.add("dwm.sonic.recipe_hint.disrupt", "Craft redstone + slimeball, use on the sonic");
        t.add("dwm.sonic.recipe_hint.shear", "Craft redstone + iron nugget, use on the sonic");
        t.add("dwm.sonic.recipe_hint.tardis_pair", "Use on your TARDIS to pair");
        t.add("dwm.sonic.tardis_not_recognised", "This TARDIS does not recognise you");
        t.add("dwm.sonic.tardis_paired", "Screwdriver paired with this TARDIS");
        t.add("dwm.sonic.wrong_setting_seal_or_scan", "Wrong setting — Needs Seal or Scan");
        t.add("dwm.sonic.scan.title", "SCAN");
        t.add("dwm.sonic.scan.oxygen", "Oxygen");
        t.add("dwm.sonic.scan.temperature", "Temperature");
        t.add("dwm.sonic.scan.radiation", "Radiation");
        t.add("dwm.sonic.scan.waterlogged", "Waterlogged");
        t.add("dwm.sonic.scan.locked", "Locked");
        t.add("dwm.sonic.scan.cloaked", "Cloaked");
        t.add("dwm.sonic.scan.phase", "Phase: %s");
        t.add("dwm.sonic.scan.artron", "Artron");
        t.add("dwm.sonic.scan.artron_empty", "Artron: empty");
        t.add("dwm.sonic.scan.labeled", "%s: %s");
        t.add("dwm.sonic.scan.percent", "%s%%");
        t.add("dwm.sonic.scan.yes", "yes");
        t.add("dwm.sonic.scan.no", "no");
        t.add("dwm.sonic.scan.no_signal", "No exterior signal");
        t.add("dwm.sonic.ping.located", "TARDIS located");
        t.add("dwm.sonic.ping.cloak_not_fitted", "cloak not fitted");
        t.add("dwm.sonic.ping.cloak_not_engaged", "cloak not engaged");
        t.add("dwm.sonic.ping.no_signal", "no signal");
        t.add("dwm.gui.sonic_field_mode.hint", "Scroll or \u2190 \u2192 to change \u00b7 Release sneak to select");
        t.add("dwm.gui.sonic_field_mode.locked", "%s (locked)");
        t.add("dwm.gui.sonic_field_mode.locked_hint", "%s — %s");
        addItem(t, DWMItems.TARDIS_KEY, "TARDIS Key");
        t.add("dwm.key.bound", "Key bound to this TARDIS");
        t.add("dwm.key.bind_not_owner", "Only the TARDIS owner can bind a key");
        t.add("dwm.key.wrong_tardis", "This key is bound to another TARDIS");
        t.add("dwm.key.tooltip.unbound", "Unbound");
        t.add("dwm.key.tooltip.bound", "Bound to a TARDIS");
        t.add("dwm.tardis.claimed", "This TARDIS is yours");
        addItem(t, DWMItems.STATTENHEIM_REMOTE, "Stattenheim Remote");
        addItem(t, DWMItems.LASER_GUN, "Dalek Laser Gun");
        t.add("item.dwm.laser_gun.tooltip", "Fires a Dalek laser bolt");
        addItem(t, DWMItems.FIELD_GUIDE, "Field Guide");
        addItem(t, DWMItems.CIRCUIT_STABILISERS, "Stabilisers Circuit");
        addItem(t, DWMItems.CIRCUIT_WAYPOINTS, "Waypoints Circuit");
        addItem(t, DWMItems.CIRCUIT_FAST_RETURN, "Fast Return Circuit");
        addItem(t, DWMItems.CIRCUIT_COORDINATE_LOCKS, "Coordinate Locks Circuit");
        addItem(t, DWMItems.CIRCUIT_PLANET_LOCATOR, "Planet Locator Circuit");
        addItem(t, DWMItems.CIRCUIT_TELEPATHIC, "Telepathic Circuit");
        addItem(t, DWMItems.CIRCUIT_CLOAK, "Cloak Circuit");
        addItem(t, DWMItems.CIRCUIT_CHAMELEON, "Chameleon Circuit");
        addItem(t, DWMItems.CIRCUIT_REMOTE_SUMMON, "Remote Summon Circuit");
        addItem(t, DWMItems.CIRCUIT_PLAYER_LOCATOR, "Player Locator Circuit");
        t.add("dwm.circuit.planet_locator", "Planet locator");
        t.add("dwm.circuit.waypoints", "Waypoints");
        t.add("dwm.circuit.player_locator", "Player locator");
        t.add("dwm.circuit.telepathic", "Telepathic circuit");
        t.add("dwm.circuit.fast_return", "Fast return");
        t.add("dwm.circuit.cloak", "Cloak");
        t.add("dwm.circuit.chameleon", "Chameleon circuit");
        t.add("dwm.circuit.coordinate_locks", "Coordinate locks");
        t.add("dwm.circuit.stabilisers", "Stabilisers");
        t.add("dwm.circuit.remote_summon", "Remote summon");
        t.add("dwm.console.circuit_mismatch", "%s does not match %s");
        t.add("dwm.console.circuit_already_fitted", "%s already fitted");
        t.add("dwm.console.circuit_installed", "Fitted %s");
        t.add("dwm.stattenheim.summoned", "TARDIS incoming");
        t.add("dwm.stattenheim.restored", "TARDIS restored");
        t.add("dwm.stattenheim.no_tardis", "You do not own a TARDIS");
        t.add("dwm.stattenheim.in_progress", "TARDIS is already travelling");
        t.add("dwm.stattenheim.invalid_landing", "Cannot land here");
        t.add("dwm.stattenheim.unavailable", "Cannot summon the TARDIS");
        t.add("dwm.console.circuit_broken", "This circuit is broken");
        t.add("dwm.console.not_owner", "You do not own this TARDIS");
    }

    private static void addBuildingBlocks(TranslationBuilder t) {
        addBlockItem(t, DWMBlocks.BLACK_CHRONOPLASM_POWDER, "Black Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.BLUE_CHRONOPLASM_POWDER, "Blue Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.BROWN_CHRONOPLASM_POWDER, "Brown Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.CYAN_CHRONOPLASM_POWDER, "Cyan Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.GREEN_CHRONOPLASM_POWDER, "Green Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.LIGHT_BLUE_CHRONOPLASM_POWDER, "Light Blue Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.LIGHT_GRAY_CHRONOPLASM_POWDER, "Light Gray Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.LIME_CHRONOPLASM_POWDER, "Lime Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.MAGENTA_CHRONOPLASM_POWDER, "Magenta Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.ORANGE_CHRONOPLASM_POWDER, "Orange Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.PINK_CHRONOPLASM_POWDER, "Pink Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.RED_CHRONOPLASM_POWDER, "Red Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.WHITE_CHRONOPLASM_POWDER, "White Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.YELLOW_CHRONOPLASM_POWDER, "Yellow Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.GRAY_CHRONOPLASM_POWDER, "Gray Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.PURPLE_CHRONOPLASM_POWDER, "Purple Chronoplasm Powder");
        addBlockItem(t, DWMBlocks.TEAL_CHRONOPLASM_POWDER, "Teal Chronoplasm Powder");

        addBlockItem(t, DWMBlocks.BLACK_TARDIS_WALL, "Black TARDIS Wall");
        addBlockItem(t, DWMBlocks.BLUE_TARDIS_WALL, "Blue TARDIS Wall");
        addBlockItem(t, DWMBlocks.BROWN_TARDIS_WALL, "Brown TARDIS Wall");
        addBlockItem(t, DWMBlocks.CYAN_TARDIS_WALL, "Cyan TARDIS Wall");
        addBlockItem(t, DWMBlocks.GREEN_TARDIS_WALL, "Green TARDIS Wall");
        addBlockItem(t, DWMBlocks.LIGHT_BLUE_TARDIS_WALL, "Light Blue TARDIS Wall");
        addBlockItem(t, DWMBlocks.LIGHT_GRAY_TARDIS_WALL, "Light Gray TARDIS Wall");
        addBlockItem(t, DWMBlocks.LIME_TARDIS_WALL, "Lime TARDIS Wall");
        addBlockItem(t, DWMBlocks.MAGENTA_TARDIS_WALL, "Magenta TARDIS Wall");
        addBlockItem(t, DWMBlocks.ORANGE_TARDIS_WALL, "Orange TARDIS Wall");
        addBlockItem(t, DWMBlocks.PINK_TARDIS_WALL, "Pink TARDIS Wall");
        addBlockItem(t, DWMBlocks.RED_TARDIS_WALL, "Red TARDIS Wall");
        addBlockItem(t, DWMBlocks.WHITE_TARDIS_WALL, "White TARDIS Wall");
        addBlockItem(t, DWMBlocks.YELLOW_TARDIS_WALL, "Yellow TARDIS Wall");
        addBlockItem(t, DWMBlocks.GRAY_TARDIS_WALL, "Gray TARDIS Wall");
        addBlockItem(t, DWMBlocks.PURPLE_TARDIS_WALL, "Purple TARDIS Wall");
        addBlockItem(t, DWMBlocks.TEAL_TARDIS_WALL, "Teal TARDIS Wall");

        addBlockItem(t, DWMBlocks.BLACK_ROUNDEL_A, "Black Roundel A");
        addBlockItem(t, DWMBlocks.BLUE_ROUNDEL_A, "Blue Roundel A");
        addBlockItem(t, DWMBlocks.BROWN_ROUNDEL_A, "Brown Roundel A");
        addBlockItem(t, DWMBlocks.CYAN_ROUNDEL_A, "Cyan Roundel A");
        addBlockItem(t, DWMBlocks.GREEN_ROUNDEL_A, "Green Roundel A");
        addBlockItem(t, DWMBlocks.LIGHT_BLUE_ROUNDEL_A, "Light Blue Roundel A");
        addBlockItem(t, DWMBlocks.LIGHT_GRAY_ROUNDEL_A, "Light Gray Roundel A");
        addBlockItem(t, DWMBlocks.LIME_ROUNDEL_A, "Lime Roundel A");
        addBlockItem(t, DWMBlocks.MAGENTA_ROUNDEL_A, "Magenta Roundel A");
        addBlockItem(t, DWMBlocks.ORANGE_ROUNDEL_A, "Orange Roundel A");
        addBlockItem(t, DWMBlocks.PINK_ROUNDEL_A, "Pink Roundel A");
        addBlockItem(t, DWMBlocks.RED_ROUNDEL_A, "Red Roundel A");
        addBlockItem(t, DWMBlocks.WHITE_ROUNDEL_A, "White Roundel A");
        addBlockItem(t, DWMBlocks.YELLOW_ROUNDEL_A, "Yellow Roundel A");
        addBlockItem(t, DWMBlocks.GRAY_ROUNDEL_A, "Gray Roundel A");
        addBlockItem(t, DWMBlocks.PURPLE_ROUNDEL_A, "Purple Roundel A");
        addBlockItem(t, DWMBlocks.TEAL_ROUNDEL_A, "Teal Roundel A");

        addBlockItem(t, DWMBlocks.BLACK_ROUNDEL_B, "Black Roundel B");
        addBlockItem(t, DWMBlocks.BLUE_ROUNDEL_B, "Blue Roundel B");
        addBlockItem(t, DWMBlocks.BROWN_ROUNDEL_B, "Brown Roundel B");
        addBlockItem(t, DWMBlocks.CYAN_ROUNDEL_B, "Cyan Roundel B");
        addBlockItem(t, DWMBlocks.GREEN_ROUNDEL_B, "Green Roundel B");
        addBlockItem(t, DWMBlocks.LIGHT_BLUE_ROUNDEL_B, "Light Blue Roundel B");
        addBlockItem(t, DWMBlocks.LIGHT_GRAY_ROUNDEL_B, "Light Gray Roundel B");
        addBlockItem(t, DWMBlocks.LIME_ROUNDEL_B, "Lime Roundel B");
        addBlockItem(t, DWMBlocks.MAGENTA_ROUNDEL_B, "Magenta Roundel B");
        addBlockItem(t, DWMBlocks.ORANGE_ROUNDEL_B, "Orange Roundel B");
        addBlockItem(t, DWMBlocks.PINK_ROUNDEL_B, "Pink Roundel B");
        addBlockItem(t, DWMBlocks.RED_ROUNDEL_B, "Red Roundel B");
        addBlockItem(t, DWMBlocks.WHITE_ROUNDEL_B, "White Roundel B");
        addBlockItem(t, DWMBlocks.YELLOW_ROUNDEL_B, "Yellow Roundel B");
        addBlockItem(t, DWMBlocks.GRAY_ROUNDEL_B, "Gray Roundel B");
        addBlockItem(t, DWMBlocks.PURPLE_ROUNDEL_B, "Purple Roundel B");
        addBlockItem(t, DWMBlocks.TEAL_ROUNDEL_B, "Teal Roundel B");

        addBlockItem(t, DWMBlocks.BLACK_BIG_ROUNDEL_A, "Black Big Roundel A");
        addBlockItem(t, DWMBlocks.BLUE_BIG_ROUNDEL_A, "Blue Big Roundel A");
        addBlockItem(t, DWMBlocks.BROWN_BIG_ROUNDEL_A, "Brown Big Roundel A");
        addBlockItem(t, DWMBlocks.CYAN_BIG_ROUNDEL_A, "Cyan Big Roundel A");
        addBlockItem(t, DWMBlocks.GREEN_BIG_ROUNDEL_A, "Green Big Roundel A");
        addBlockItem(t, DWMBlocks.LIGHT_BLUE_BIG_ROUNDEL_A, "Light Blue Big Roundel A");
        addBlockItem(t, DWMBlocks.LIGHT_GRAY_BIG_ROUNDEL_A, "Light Gray Big Roundel A");
        addBlockItem(t, DWMBlocks.LIME_BIG_ROUNDEL_A, "Lime Big Roundel A");
        addBlockItem(t, DWMBlocks.MAGENTA_BIG_ROUNDEL_A, "Magenta Big Roundel A");
        addBlockItem(t, DWMBlocks.ORANGE_BIG_ROUNDEL_A, "Orange Big Roundel A");
        addBlockItem(t, DWMBlocks.PINK_BIG_ROUNDEL_A, "Pink Big Roundel A");
        addBlockItem(t, DWMBlocks.RED_BIG_ROUNDEL_A, "Red Big Roundel A");
        addBlockItem(t, DWMBlocks.WHITE_BIG_ROUNDEL_A, "White Big Roundel A");
        addBlockItem(t, DWMBlocks.YELLOW_BIG_ROUNDEL_A, "Yellow Big Roundel A");
        addBlockItem(t, DWMBlocks.GRAY_BIG_ROUNDEL_A, "Gray Big Roundel A");
        addBlockItem(t, DWMBlocks.PURPLE_BIG_ROUNDEL_A, "Purple Big Roundel A");
        addBlockItem(t, DWMBlocks.TEAL_BIG_ROUNDEL_A, "Teal Big Roundel A");

        addBlockItem(t, DWMBlocks.BLACK_BIG_ROUNDEL_B, "Black Big Roundel B");
        addBlockItem(t, DWMBlocks.BLUE_BIG_ROUNDEL_B, "Blue Big Roundel B");
        addBlockItem(t, DWMBlocks.BROWN_BIG_ROUNDEL_B, "Brown Big Roundel B");
        addBlockItem(t, DWMBlocks.CYAN_BIG_ROUNDEL_B, "Cyan Big Roundel B");
        addBlockItem(t, DWMBlocks.GREEN_BIG_ROUNDEL_B, "Green Big Roundel B");
        addBlockItem(t, DWMBlocks.LIGHT_BLUE_BIG_ROUNDEL_B, "Light Blue Big Roundel B");
        addBlockItem(t, DWMBlocks.LIGHT_GRAY_BIG_ROUNDEL_B, "Light Gray Big Roundel B");
        addBlockItem(t, DWMBlocks.LIME_BIG_ROUNDEL_B, "Lime Big Roundel B");
        addBlockItem(t, DWMBlocks.MAGENTA_BIG_ROUNDEL_B, "Magenta Big Roundel B");
        addBlockItem(t, DWMBlocks.ORANGE_BIG_ROUNDEL_B, "Orange Big Roundel B");
        addBlockItem(t, DWMBlocks.PINK_BIG_ROUNDEL_B, "Pink Big Roundel B");
        addBlockItem(t, DWMBlocks.RED_BIG_ROUNDEL_B, "Red Big Roundel B");
        addBlockItem(t, DWMBlocks.WHITE_BIG_ROUNDEL_B, "White Big Roundel B");
        addBlockItem(t, DWMBlocks.YELLOW_BIG_ROUNDEL_B, "Yellow Big Roundel B");
        addBlockItem(t, DWMBlocks.GRAY_BIG_ROUNDEL_B, "Gray Big Roundel B");
        addBlockItem(t, DWMBlocks.PURPLE_BIG_ROUNDEL_B, "Purple Big Roundel B");
        addBlockItem(t, DWMBlocks.TEAL_BIG_ROUNDEL_B, "Teal Big Roundel B");

        addBlockItem(t, DWMBlocks.TARDIS_BLOCK, "TARDIS");
        addBlockItem(t, DWMBlocks.TARDIS_INTERIOR_DOOR, "TARDIS Interior Door");
        addBlockItem(t, DWMBlocks.SERIES_7_INTERIOR_DOOR, "Series 7 Interior Door");
        addBlockItem(t, DWMBlocks.FIRST_DOCTOR_CONSOLE, "First Doctor Console");
        addBlockAndItem(t, DWMBlocks.SERIES_7_CONSOLE, "Series 7 Console");
        addBlockItem(t, DWMBlocks.TARDIS_DOOR_BUTTON, "TARDIS Door Button");

        addBlockAndItem(t, DWMBlocks.TARDIS_CHAIR_SMALL, "Small TARDIS Chair");
        addBlockAndItem(t, DWMBlocks.TARDIS_CHAIR_LARGE, "Large TARDIS Chair");
        addBlockAndItem(t, DWMBlocks.DECORATIONAL_COLUMN, "Decorational Column");
        addBlockAndItem(t, DWMBlocks.TARDIS_CEILING_VENT, "TARDIS Ceiling Vent");
        addBlockAndItem(t, DWMBlocks.TARDIS_GLOBE, "TARDIS Globe");
        addBlockAndItem(t, DWMBlocks.TOYOTA_CHALKBOARD, "Chalkboard");
        addBlockAndItem(t, DWMBlocks.TOYOTA_CHALKBOARD_EASEL, "Chalkboard Easel");
        t.add(ChalkboardServer.BUSY_KEY, "Someone else is writing on this board");
        t.add("dwm.chalkboard.title", "Chalkboard");
        t.add("dwm.chalkboard.clear", "Clear board");
        t.add("dwm.chalkboard.clear_confirm", "Click again to wipe it");
        t.add("dwm.chalkboard.hint", "Click and drag to draw");
        t.add("dwm.chalkboard.section.chalk", "Chalk");
        t.add("dwm.chalkboard.section.tool", "Tool");
        t.add("dwm.chalkboard.section.brush", "Brush size");
        t.add("dwm.chalkboard.tool.draw", "Draw");
        t.add("dwm.chalkboard.tool.erase", "Erase");
        t.add("dwm.chalkboard.tool.erase.tooltip", "Rub out chalk back to the bare slate");
        t.add("dwm.chalkboard.brush.fine", "Fine");
        t.add("dwm.chalkboard.brush.medium", "Medium");
        t.add("dwm.chalkboard.brush.thick", "Thick");
        t.add("dwm.chalkboard.cancel", "Cancel");
        t.add("dwm.chalkboard.cancel.tooltip", "Close without saving your changes");
        t.add("dwm.chalkboard.done.tooltip", "Save and close");
        t.add("dwm.chalkboard.edges.show", "Show board edges");
        t.add("dwm.chalkboard.edges.hide", "Hide board edges");
        t.add("dwm.chalkboard.edges.tooltip", "Dashed lines show where one board ends and the next begins");
        t.add("dwm.chalkboard.chalk.dust", "Dust");
        t.add("dwm.chalkboard.chalk.white", "White chalk");
        t.add("dwm.chalkboard.chalk.yellow", "Yellow chalk");
        t.add("dwm.chalkboard.chalk.pink", "Pink chalk");
        t.add("dwm.chalkboard.chalk.blue", "Blue chalk");
        t.add("dwm.chalkboard.chalk.green", "Green chalk");
        t.add("dwm.chalkboard.chalk.orange", "Orange chalk");
        addBlockAndItem(t, DWMBlocks.TARDIS_COMPACT_SCANNER, "Compact TARDIS Scanner");
        addBlockAndItem(t, DWMBlocks.TARDIS_FULL_SCANNER, "Full TARDIS Scanner");
        addBlockAndItem(t, DWMBlocks.TIME_ROTOR_COLUMN, "Time Rotor Column");
        addBlockAndItem(t, DWMBlocks.TIME_ROTOR_CROWN, "Time Rotor Crown");
        addMonitorScreens(t);
    }

    private static void addMonitorScreens(TranslationBuilder t) {
        t.add("dwm.monitor.page.location", "LOCATION");
        t.add("dwm.monitor.page.destination", "DESTINATION");
        t.add("dwm.monitor.page.systems", "SYSTEMS");
        t.add("dwm.monitor.page.atmosphere", "ATMOSPHERE");
        t.add("dwm.monitor.no_signal", "NO SIGNAL");
        t.add("dwm.monitor.no_signal_hint", "Not inside a TARDIS");
        t.add("dwm.monitor.no_exterior", "No exterior");
        t.add("dwm.monitor.time_vortex", "Time Vortex");
        t.add("dwm.monitor.coords", "X %s  Y %s  Z %s");
        t.add("dwm.monitor.phase.idle", "Landed");
        t.add("dwm.monitor.phase.dematerialising", "Dematerialising");
        t.add("dwm.monitor.phase.in_flight", "In flight");
        t.add("dwm.monitor.phase.materialising", "Materialising");
        t.add("dwm.monitor.mode", "Mode: %s");
        t.add("dwm.monitor.mode.biome", "Biome");
        t.add("dwm.monitor.mode.waypoint", "Waypoint");
        t.add("dwm.monitor.mode.player", "Player");
        t.add("dwm.monitor.mode.fast_return", "Fast return");
        t.add("dwm.monitor.mode.telepathic", "Telepathic");
        t.add("dwm.monitor.target_unset", "No target set");
        t.add("dwm.monitor.telepathic_target", "Home or world spawn");
        t.add("dwm.monitor.stabilisers", "Stabilisers: %s");
        t.add("dwm.monitor.on", "On");
        t.add("dwm.monitor.off", "Off");
        t.add("dwm.monitor.locks", "Locks: %s");
        t.add("dwm.monitor.locks_none", "None");
        t.add("dwm.monitor.artron", "Artron %s%%");
        t.add("dwm.monitor.doors.open", "Doors: Open");
        t.add("dwm.monitor.doors.closed", "Doors: Closed");
        t.add("dwm.monitor.doors.locked", "Doors: Locked");
        t.add("dwm.monitor.cloak.engaged", "Cloak: Engaged");
        t.add("dwm.monitor.cloak.off", "Cloak: Off");
        t.add("dwm.monitor.shell", "Shell: %s");
        t.add("dwm.monitor.circuits", "Circuits %s/%s");
        t.add("dwm.monitor.atmosphere_no_signal", "No signal in flight");
        t.add("dwm.monitor.oxygen", "O2");
        t.add("dwm.monitor.pressure", "Press.");
        t.add("dwm.monitor.temperature", "Temp");
        t.add("dwm.monitor.radiation", "Rad");
        t.add("dwm.monitor.wing.artron", "ARTRON");
        t.add("dwm.monitor.wing.status", "STATUS");
        t.add("dwm.monitor.wing.phase.idle", "LANDED");
        t.add("dwm.monitor.wing.phase.dematerialising", "DEMAT");
        t.add("dwm.monitor.wing.phase.in_flight", "VORTEX");
        t.add("dwm.monitor.wing.phase.materialising", "MAT");
    }

    private static void addGallifreyStoneFamily(TranslationBuilder t) {
        addBlockAndItem(t, DWMBlocks.GALLIFREY_STONE, "Gallifrey Stone");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_STONE_BRICKS, "Gallifrey Stone Bricks");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_STONE_BRICK_STAIRS, "Gallifrey Stone Brick Stairs");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_STONE_BRICK_SLAB, "Gallifrey Stone Brick Slab");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_STONE_BRICK_WALL, "Gallifrey Stone Brick Wall");
        addBlockAndItem(t, DWMBlocks.CHISELED_GALLIFREY_STONE_BRICKS, "Chiseled Gallifrey Stone Bricks");
        addBlockAndItem(t, DWMBlocks.CRACKED_GALLIFREY_STONE_BRICKS, "Cracked Gallifrey Stone Bricks");
        addBlockAndItem(t, DWMBlocks.MOSSY_GALLIFREY_STONE_BRICKS, "Mossy Gallifrey Stone Bricks");
        addBlockAndItem(t, DWMBlocks.MOSSY_GALLIFREY_STONE_BRICK_STAIRS, "Mossy Gallifrey Stone Brick Stairs");
        addBlockAndItem(t, DWMBlocks.MOSSY_GALLIFREY_STONE_BRICK_SLAB, "Mossy Gallifrey Stone Brick Slab");
        addBlockAndItem(t, DWMBlocks.MOSSY_GALLIFREY_STONE_BRICK_WALL, "Mossy Gallifrey Stone Brick Wall");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_COBBLESTONE, "Gallifrey Cobblestone");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_COBBLESTONE_STAIRS, "Gallifrey Cobblestone Stairs");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_COBBLESTONE_SLAB, "Gallifrey Cobblestone Slab");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_COBBLESTONE_WALL, "Gallifrey Cobblestone Wall");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE, "Mossy Gallifrey Cobblestone");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE_STAIRS, "Mossy Gallifrey Cobblestone Stairs");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE_SLAB, "Mossy Gallifrey Cobblestone Slab");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_MOSSY_COBBLESTONE_WALL, "Mossy Gallifrey Cobblestone Wall");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_SMOOTH_STONE, "Gallifrey Smooth Stone");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_SMOOTH_STONE_SLAB, "Gallifrey Smooth Stone Slab");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_SANDSTONE, "Gallifrey Sandstone");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_CUT_SANDSTONE, "Gallifrey Cut Sandstone");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_CHISELED_SANDSTONE, "Chiseled Gallifrey Sandstone");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_SAND, "Gallifrey Sand");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_DIRT, "Gallifrey Dirt");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_COARSE_DIRT, "Gallifrey Coarse Dirt");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_GRASS_BLOCK, "Gallifrey Grass");
    }

    private static void addOrangeSandFamily(TranslationBuilder t) {
        addBlockAndItem(t, DWMBlocks.ORANGE_SAND, "Orange Sand");
        addBlockAndItem(t, DWMBlocks.ORANGE_SANDSTONE, "Orange Sandstone");
        addBlockAndItem(t, DWMBlocks.ORANGE_SANDSTONE_STAIRS, "Orange Sandstone Stairs");
        addBlockAndItem(t, DWMBlocks.ORANGE_SANDSTONE_SLAB, "Orange Sandstone Slab");
        addBlockAndItem(t, DWMBlocks.ORANGE_SANDSTONE_WALL, "Orange Sandstone Wall");
        addBlockAndItem(t, DWMBlocks.TOYOTA_RAILING, "Toyota Railing");
        addBlockAndItem(t, DWMBlocks.TOYOTA_ARCH_RIB, "Toyota Arch Rib");
        addBlockAndItem(t, DWMBlocks.TOYOTA_ARCH_RIB_TOP, "Toyota Arch Rib (Crown)");
        addBlockAndItem(t, DWMBlocks.TOYOTA_DOOR_FRAME, "Toyota Door Frame");
        addBlockAndItem(t, DWMBlocks.TOYOTA_BENCH, "Toyota Bench");
        addBlockAndItem(t, DWMBlocks.TOYOTA_HALL_DOOR_FRAME, "Toyota Hall Door Frame");
        addBlockAndItem(t, DWMBlocks.TOYOTA_HALL_RIB, "Toyota Hall Rib");
        addBlockAndItem(t, DWMBlocks.TOYOTA_HALL_WALL, "Toyota Hall Wall");
        addBlockAndItem(t, DWMBlocks.TOYOTA_HALL_WALL_LAMP, "Toyota Hall Wall Lamp");
        addBlockAndItem(t, DWMBlocks.TOYOTA_HALL_CORNER, "Toyota Hall Corner");
        addBlockAndItem(t, DWMBlocks.TOYOTA_HALL_WALL_PIPES, "Toyota Hall Wall Pipes");
        addBlockAndItem(t, DWMBlocks.TOYOTA_HALL_BULKHEAD, "Toyota Hall Bulkhead");
        addBlockAndItem(t, DWMBlocks.TOYOTA_HALL_CEILING, "Toyota Hall Ceiling");
        addBlockAndItem(t, DWMBlocks.TOYOTA_WALL_PANEL, "Toyota Wall Panel");
        addBlockAndItem(t, DWMBlocks.TOYOTA_COPPER_TRIM, "Toyota Copper Trim");
        addBlockAndItem(t, DWMBlocks.TOYOTA_FLOOR_PLATE, "Toyota Floor Plate");
        addBlockAndItem(t, DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS, "Toyota Floor Plate Stairs");
        addBlockAndItem(t, DWMBlocks.TOYOTA_FLOOR_PLATE_SLAB, "Toyota Floor Plate Slab");
        addBlockAndItem(t, DWMBlocks.TOYOTA_FLOOR_GRILLE, "Toyota Floor Grille");
        addBlockAndItem(t, DWMBlocks.TOYOTA_CIRCUIT_PANEL_STRAIGHT, "Toyota Circuit Panel (Straight)");
        addBlockAndItem(t, DWMBlocks.TOYOTA_CIRCUIT_PANEL_CORNER, "Toyota Circuit Panel (Corner)");
        addBlockAndItem(t, DWMBlocks.TOYOTA_CIRCUIT_PANEL_TEE, "Toyota Circuit Panel (Tee)");
        addBlockAndItem(t, DWMBlocks.TOYOTA_CIRCUIT_PANEL_END, "Toyota Circuit Panel (End)");
        addBlockAndItem(t, DWMBlocks.TOYOTA_ROUNDEL, "Toyota Roundel");
        addBlockAndItem(t, DWMBlocks.TOYOTA_RING_LIGHT, "Toyota Ring Light");
        addBlockAndItem(t, DWMBlocks.TOYOTA_LED_STRIP, "Toyota LED Strip");
        addBlockAndItem(t, DWMBlocks.CUT_ORANGE_SANDSTONE, "Cut Orange Sandstone");
        addBlockAndItem(t, DWMBlocks.CUT_ORANGE_SANDSTONE_SLAB, "Cut Orange Sandstone Slab");
        addBlockAndItem(t, DWMBlocks.CHISELED_ORANGE_SANDSTONE, "Chiseled Orange Sandstone");
        addBlockAndItem(t, DWMBlocks.SMOOTH_ORANGE_SANDSTONE, "Smooth Orange Sandstone");
        addBlockAndItem(t, DWMBlocks.SMOOTH_ORANGE_SANDSTONE_STAIRS, "Smooth Orange Sandstone Stairs");
        addBlockAndItem(t, DWMBlocks.SMOOTH_ORANGE_SANDSTONE_SLAB, "Smooth Orange Sandstone Slab");
    }

    private static void addMondasGround(TranslationBuilder t) {
        addBlockAndItem(t, DWMBlocks.PERMAFROST, "Permafrost");
        addBlockAndItem(t, DWMBlocks.FROZEN_PERMAFROST, "Frozen Permafrost");
        addBlockAndItem(t, DWMBlocks.THERMAL_MOSS, "Thermal Moss");
    }

    private static void addPetrifiedFamily(TranslationBuilder t) {
        addBlockAndItem(t, DWMBlocks.PETRIFIED_LOG, "Petrified Log");
        addBlockAndItem(t, DWMBlocks.PETRIFIED_WOOD, "Petrified Wood");
        addBlockAndItem(t, DWMBlocks.STRIPPED_PETRIFIED_LOG, "Stripped Petrified Log");
        addBlockAndItem(t, DWMBlocks.STRIPPED_PETRIFIED_WOOD, "Stripped Petrified Wood");
        addBlockAndItem(t, DWMBlocks.PETRIFIED_PLANKS, "Petrified Planks");
        addBlockAndItem(t, DWMBlocks.PETRIFIED_STAIRS, "Petrified Stairs");
        addBlockAndItem(t, DWMBlocks.PETRIFIED_SLAB, "Petrified Slab");
        addBlockAndItem(t, DWMBlocks.PETRIFIED_WALL, "Petrified Wall");
    }

    private static void addCitadelFamily(TranslationBuilder t) {
        addBlockAndItem(t, DWMBlocks.CITADEL_WALL, "Citadel Wall");
        addBlockAndItem(t, DWMBlocks.CITADEL_PANEL, "Citadel Panel");
        addBlockAndItem(t, DWMBlocks.CITADEL_TILE, "Citadel Tile");
        addBlockAndItem(t, DWMBlocks.CITADEL_GLASS, "Citadel Glass");
    }

    private static void addGallifreyPlants(TranslationBuilder t) {
        addBlockAndItem(t, DWMBlocks.FLOWER_OF_REMEMBRANCE, "Flower of Remembrance");
        t.add(DWMBlocks.POTTED_FLOWER_OF_REMEMBRANCE, "Potted Flower of Remembrance");
        addBlockAndItem(t, DWMBlocks.MOONLIGHT_BLOOM, "Moonlight Bloom");
        t.add(DWMBlocks.POTTED_MOONLIGHT_BLOOM, "Potted Moonlight Bloom");
        addBlockAndItem(t, DWMBlocks.SACCHARINE_CANE, "Saccharine Cane");
        addBlockAndItem(t, DWMBlocks.VARGA_PLANT, "Varga Plant");
        addBlockAndItem(t, DWMBlocks.GRAVELIGHT_FUNGUS, "Gravelight");
        addBlockAndItem(t, DWMBlocks.SCORCHBRIAR, "Scorchbriar");
        addBlockAndItem(t, DWMBlocks.WRAITHREED, "Wraithreed");
        t.add(DWMBlocks.ASHWHEAT, "Ashwheat");
        t.add(DWMItems.ASHWHEAT_SEEDS, "Ashwheat Seeds");
    }

    private static void addMondasPlants(TranslationBuilder t) {
        addBlockAndItem(t, DWMBlocks.RIMEBLOOM, "Rimebloom");
        t.add(DWMBlocks.POTTED_RIMEBLOOM, "Potted Rimebloom");
        addBlockAndItem(t, DWMBlocks.FROST_LICHEN, "Frost Lichen");
        addBlockAndItem(t, DWMBlocks.VENTCAP, "Ventcap");
        t.add(DWMBlocks.HEATROOT, "Heatroot");
        t.add(DWMItems.HEATROOT, "Heatroot");
    }

    private static void addAzbantiumSet(TranslationBuilder t) {
        addBlockAndItem(t, DWMBlocks.AZBANTIUM_ORE, "Azbantium Ore");
        addBlockAndItem(t, DWMBlocks.AZBANTIUM_BLOCK, "Azbantium Block");
        addItem(t, DWMItems.AZBANTIUM, "Azbantium");
        addItem(t, DWMItems.AZBANTIUM_SWORD, "Azbantium Sword");
        addItem(t, DWMItems.AZBANTIUM_SHOVEL, "Azbantium Shovel");
        addItem(t, DWMItems.AZBANTIUM_PICKAXE, "Azbantium Pickaxe");
        addItem(t, DWMItems.AZBANTIUM_AXE, "Azbantium Axe");
        addItem(t, DWMItems.AZBANTIUM_HOE, "Azbantium Hoe");
        addItem(t, DWMItems.AZBANTIUM_HELMET, "Azbantium Helmet");
        addItem(t, DWMItems.AZBANTIUM_CHESTPLATE, "Azbantium Chestplate");
        addItem(t, DWMItems.AZBANTIUM_LEGGINGS, "Azbantium Leggings");
        addItem(t, DWMItems.AZBANTIUM_BOOTS, "Azbantium Boots");
        addItem(t, DWMItems.EVA_SUIT_HELMET, "EVA Suit Helmet");
        addItem(t, DWMItems.EVA_SUIT_CHESTPLATE, "EVA Suit Chestplate");
        addItem(t, DWMItems.EVA_SUIT_LEGGINGS, "EVA Suit Leggings");
        addItem(t, DWMItems.EVA_SUIT_BOOTS, "EVA Suit Boots");
        addItem(t, DWMItems.RADIATION_METER, "Radiation Meter");
    }

    private static void addSteelSet(TranslationBuilder t) {
        addItem(t, DWMItems.STEEL_INGOT, "Steel Ingot");
        addItem(t, DWMItems.STEEL_SWORD, "Steel Sword");
        addItem(t, DWMItems.STEEL_SHOVEL, "Steel Shovel");
        addItem(t, DWMItems.STEEL_PICKAXE, "Steel Pickaxe");
        addItem(t, DWMItems.STEEL_AXE, "Steel Axe");
        addItem(t, DWMItems.STEEL_HOE, "Steel Hoe");
        addItem(t, DWMItems.STEEL_SCRAP, "Steel Scrap");
        addItem(t, DWMItems.CYBER_COMPONENT, "Cyber Component");
        addBlockAndItem(t, DWMBlocks.STEEL_PLATING, "Steel Plating");
        addBlockAndItem(t, DWMBlocks.STEEL_PLATING_STAIRS, "Steel Plating Stairs");
        addBlockAndItem(t, DWMBlocks.STEEL_PLATING_SLAB, "Steel Plating Slab");
        addBlockAndItem(t, DWMBlocks.STEEL_PLATING_WALL, "Steel Plating Wall");
        addBlockAndItem(t, DWMBlocks.STEEL_CONTROL_PANEL, "Steel Control Panel");
        addBlockAndItem(t, DWMBlocks.STEEL_GRATING, "Steel Grating");
        addBlockAndItem(t, DWMBlocks.STEEL_PILLAR, "Steel Pillar");
        addBlockAndItem(t, DWMBlocks.STEEL_LAMP, "Steel Lamp");
        addBlockAndItem(t, DWMBlocks.STEEL_DOOR, "Steel Door");
        addBlockAndItem(t, DWMBlocks.CONVERSION_CHAMBER, "Conversion Chamber");
    }

    private static void addDalekaniumSet(TranslationBuilder t) {
        addBlockAndItem(t, DWMBlocks.DALEKANIUM_ORE, "Dalekanium Ore");
        addBlockAndItem(t, DWMBlocks.SILVER_DALEKANIUM_PANEL, "Silver Dalekanium Panel");
        addBlockAndItem(t, DWMBlocks.SILVER_DALEKANIUM_RIVETED_WALL, "Silver Dalekanium Riveted Wall");
        addBlockAndItem(t, DWMBlocks.BRONZE_DALEKANIUM_PANEL, "Bronze Dalekanium Panel");
        addBlockAndItem(t, DWMBlocks.BRONZE_DALEKANIUM_RIVETED_WALL, "Bronze Dalekanium Riveted Wall");
        addItem(t, DWMItems.SILVER_DALEKANIUM_INGOT, "Silver Dalekanium Ingot");
        addItem(t, DWMItems.BRONZE_DALEKANIUM_INGOT, "Bronze Dalekanium Ingot");
        addItem(t, DWMItems.SILVER_DALEKANIUM_SWORD, "Silver Dalekanium Sword");
        addItem(t, DWMItems.SILVER_DALEKANIUM_SHOVEL, "Silver Dalekanium Shovel");
        addItem(t, DWMItems.SILVER_DALEKANIUM_PICKAXE, "Silver Dalekanium Pickaxe");
        addItem(t, DWMItems.SILVER_DALEKANIUM_AXE, "Silver Dalekanium Axe");
        addItem(t, DWMItems.SILVER_DALEKANIUM_HOE, "Silver Dalekanium Hoe");
        addItem(t, DWMItems.BRONZE_DALEKANIUM_SWORD, "Bronze Dalekanium Sword");
        addItem(t, DWMItems.BRONZE_DALEKANIUM_SHOVEL, "Bronze Dalekanium Shovel");
        addItem(t, DWMItems.BRONZE_DALEKANIUM_PICKAXE, "Bronze Dalekanium Pickaxe");
        addItem(t, DWMItems.BRONZE_DALEKANIUM_AXE, "Bronze Dalekanium Axe");
        addItem(t, DWMItems.BRONZE_DALEKANIUM_HOE, "Bronze Dalekanium Hoe");
    }

    private static void addZeitonSet(TranslationBuilder t) {
        addBlockAndItem(t, DWMBlocks.ZEITON_ORE, "Zeiton Ore");
        addItem(t, DWMItems.ZEITON_CRYSTALS, "Zeiton Crystals");
        addItem(t, DWMItems.ZEITON_POWDER, "Zeiton Powder");
        addItem(t, DWMItems.FERRITE_POWDER, "Ferrite Powder");
    }

    private static void addGallifreyVanillaOres(TranslationBuilder t) {
        addBlockAndItem(t, DWMBlocks.GALLIFREY_COAL_ORE, "Gallifrey Coal Ore");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_IRON_ORE, "Gallifrey Iron Ore");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_GOLD_ORE, "Gallifrey Gold Ore");
        addBlockAndItem(t, DWMBlocks.GALLIFREY_DIAMOND_ORE, "Gallifrey Diamond Ore");
    }

    private static void addMisc(TranslationBuilder t) {
        t.add(DWMEntityTypes.TARDIS_SEAT, "TARDIS Seat");
        t.add(DWMEntityTypes.CONSOLE_CONTROL, "Console Control");
        t.add(DWMEntityTypes.BROAKIR, "Broakir");
        addItem(t, DWMItems.BROAKIR_SPAWN_EGG, "Broakir Spawn Egg");
        t.add(DWMEntityTypes.FLUTTERWING, "Flutterwing");
        addItem(t, DWMItems.FLUTTERWING_SPAWN_EGG, "Flutterwing Spawn Egg");
        t.add(DWMEntityTypes.MEWING_DOG, "Mewing Dog");
        addItem(t, DWMItems.MEWING_DOG_SPAWN_EGG, "Mewing Dog Spawn Egg");
        t.add(DWMEntityTypes.FROSTBACK, "Frostback");
        addItem(t, DWMItems.FROSTBACK_SPAWN_EGG, "Frostback Spawn Egg");
        t.add(DWMEntityTypes.LANTERNMOTH, "Lanternmoth");
        addItem(t, DWMItems.LANTERNMOTH_SPAWN_EGG, "Lanternmoth Spawn Egg");
        t.add(DWMEntityTypes.TIME_LORD, "Time Lord");
        addItem(t, DWMItems.TIME_LORD_SPAWN_EGG, "Time Lord Spawn Egg");
        t.add(DWMEntityTypes.THAL, "Thal");
        addItem(t, DWMItems.THAL_SPAWN_EGG, "Thal Spawn Egg");
        t.add(DWMEntityTypes.MONDASIAN, "Mondasian");
        addItem(t, DWMItems.MONDASIAN_SPAWN_EGG, "Mondasian Spawn Egg");
        t.add(DWMEntityTypes.WEEPING_ANGEL, "Weeping Angel");
        addItem(t, DWMItems.WEEPING_ANGEL_SPAWN_EGG, "Weeping Angel Spawn Egg");
        t.add(DWMEntityTypes.DALEK, "Dalek");
        addItem(t, DWMItems.DALEK_SPAWN_EGG, "Dalek Spawn Egg");
        t.add(DWMEntityTypes.PARADIGM_DALEK, "Paradigm Dalek");
        addItem(t, DWMItems.PARADIGM_DALEK_SPAWN_EGG, "Paradigm Dalek Spawn Egg");
        t.add(DWMEntityTypes.DALEK_MUTANT, "Dalek Mutant");
        addItem(t, DWMItems.DALEK_MUTANT_SPAWN_EGG, "Dalek Mutant Spawn Egg");
        t.add(DWMEntityTypes.CYBERMONDAN, "CyberMondan");
        addItem(t, DWMItems.CYBERMONDAN_SPAWN_EGG, "CyberMondan Spawn Egg");
        t.add(DWMEntityTypes.CYBUS_CYBERMAN, "Cybus Cyberman");
        addItem(t, DWMItems.CYBUS_CYBERMAN_SPAWN_EGG, "Cybus Cyberman Spawn Egg");
        t.add(DWMEntityTypes.CYBERMASTER, "Cybermaster");
        addItem(t, DWMItems.CYBERMASTER_SPAWN_EGG, "Cybermaster Spawn Egg");
        t.add(DWMEntityTypes.WEAPONS_GRADE_CYBERMAN, "Weapons-Grade Cyberman");
        addItem(t, DWMItems.WEAPONS_GRADE_CYBERMAN_SPAWN_EGG, "Weapons-Grade Cyberman Spawn Egg");
        t.add(DWMEntityTypes.DALEK_LASER, "Dalek Laser");
        t.add("dimension.dwm.gallifrey", "Gallifrey");
        t.add("dimension.dwm.skaro", "Skaro");
        t.add("dimension.dwm.mondas", "Mondas");
        t.add("dwm.mondas.bed.no_sleep", "Morning never comes on Mondas");
        t.add("biome.dwm.gallifrey_plains", "Gallifrey Plains");
        t.add("biome.dwm.gallifrey_forest", "Gallifrey Forest");
        t.add("tag.item.dwm.gallifrey_plants", "Gallifrey Plants");
        t.add("tag.item.dwm.skaro_plants", "Skaro Plants");
        t.add("tag.item.dwm.azbantium_ores", "Azbantium Ores");
        t.add("tag.item.dwm.zeiton_ores", "Zeiton Ores");
        t.add("tag.item.dwm.dalekanium_ores", "Dalekanium Ores");
        t.add("tag.item.dwm.dalekanium_architecture", "Dalekanium Architecture");
        t.add("tag.item.dwm.silver_dalekanium_architecture", "Silver Dalekanium Architecture");
        t.add("tag.item.dwm.bronze_dalekanium_architecture", "Bronze Dalekanium Architecture");
        t.add("tag.item.dwm.repairs_azbantium_equipment", "Azbantium Equipment Repair Materials");
        t.add("tag.item.dwm.repairs_steel_equipment", "Steel Equipment Repair Materials");
        t.add("tag.item.dwm.repairs_silver_dalekanium_equipment", "Silver Dalekanium Equipment Repair Materials");
        t.add("tag.item.dwm.repairs_bronze_dalekanium_equipment", "Bronze Dalekanium Equipment Repair Materials");
        t.add("tag.item.dwm.repairs_eva_suit", "EVA Suit Repair Materials");
        t.add("tag.item.dwm.eva_suit", "EVA Suit");
        t.add("death.attack.radiation", "%1$s was irradiated");
        t.add("death.attack.radiation.player", "%1$s was irradiated whilst fighting %2$s");
        t.add("biome.dwm.gallifrey_wastes", "Gallifrey Wastes");
        t.add("biome.dwm.gallifrey_badlands", "Gallifrey Badlands");
        t.add("biome.dwm.skaro_irradiated_wastes", "Irradiated Wastes");
        t.add("biome.dwm.skaro_petrified_jungle", "Petrified Jungle");
        t.add("biome.dwm.skaro_drammankin_mire", "Drammankin Mire");
        t.add("biome.dwm.skaro_drammankin_mountains", "Drammankin Mountains");
        t.add("biome.dwm.skaro_thal_plateau", "Thal Plateau");
        t.add("biome.dwm.mondas_frost_plains", "Frost Plains");
        t.add("biome.dwm.mondas_frostwood", "Frostwood");
        t.add("biome.dwm.mondas_machine_fields", "Machine Fields");
        t.add("biome.dwm.mondas_thermal_caverns", "Thermal Caverns");
        t.add("dwm.console.biome_selector", "Biome selector");
        t.add("dwm.console.biome_selected", "Biome: %s");
        t.add("dwm.console.biome_unavailable", "No biomes available for this dimension");
        t.add("dwm.console.waypoint_selector", "Waypoint selector");
        t.add("dwm.console.player_locator", "Player locator");
        t.add("dwm.console.planet_locator", "Planet locator");
        t.add("dwm.console.dimension_selected", "Dimension: %s");
        t.add("dwm.console.dimension_unavailable", "No dimensions available");
        t.add("dwm.console.chameleon_circuit", "Chameleon circuit");
        t.add("dwm.console.materialisation_lever", "Materialisation lever");
        t.add("dwm.console.fast_return", "Fast return");
        t.add("dwm.console.fast_return_selected", "Fast return (%s/%s): %s %s, %s, %s");
        t.add("dwm.console.fast_return_empty", "No previous location");
        t.add("dwm.console.fast_return_unavailable", "Fast return unavailable");
        t.add("dwm.console.stabilisers", "Stabilisers");
        t.add("dwm.console.stabilisers_on", "Stabilisers: On");
        t.add("dwm.console.stabilisers_off", "Stabilisers: Off");
        t.add("dwm.console.stabilisers_unavailable", "Stabilisers unavailable");
        t.add("dwm.console.materialisation_lever_pulled", "Materialisation lever engaged");
        t.add("dwm.console.travel_unavailable", "Unable to travel — set a destination and ensure the exterior is linked");
        t.add("dwm.console.travel_in_flight", "TARDIS is already in flight");
        t.add("dwm.console.travel_in_progress", "Travel sequence already in progress");
        t.add("dwm.console.travel_player_offline", "Selected player is offline — cannot materialise");
        t.add("dwm.console.travel_invalid_landing", "No valid landing site nearby — stay in flight");
        t.add("dwm.console.waypoint_unavailable", "Waypoint selector unavailable");
        t.add("dwm.console.waypoint_saved", "Waypoint saved: %s");
        t.add("dwm.console.waypoint_save_failed", "Unable to save waypoint");
        t.add("dwm.console.waypoint_deleted", "Waypoint deleted");
        t.add("dwm.console.waypoint_delete_failed", "Unable to delete waypoint");
        t.add("dwm.console.waypoint_selected", "Waypoint set as destination");
        t.add("dwm.console.waypoint_cleared", "Destination cleared");
        t.add("dwm.console.waypoint_select_failed", "Unable to select waypoint");
        t.add("dwm.console.waypoint_renamed", "Waypoint renamed: %s");
        t.add("dwm.console.waypoint_rename_failed", "Unable to rename waypoint");
        t.add("dwm.console.player_locator_unavailable", "Player locator unavailable");
        t.add("dwm.console.player_locator_selected", "Player set as destination");
        t.add("dwm.console.player_locator_select_failed", "Unable to select player");
        t.add("dwm.console.player_locator_offline", "That player is no longer online");
        t.add("dwm.console.chameleon_unavailable", "Chameleon circuit unavailable");
        t.add("dwm.console.chameleon_selected", "Chameleon: %s");
        t.add("dwm.console.oxygen", "Oxygen: %s%%");
        t.add("dwm.console.pressure", "Pressure: %s%%");
        t.add("dwm.console.temperature", "Temperature: %s%%");
        t.add("dwm.console.radiation", "Radiation: %s%%");
        t.add("dwm.console.reader_no_signal", "No exterior signal");
        t.add("dwm.console.reader_unavailable", "Reader unavailable");
        t.add("dwm.console.artron", "Artron reserves: %s%%");
        t.add("dwm.console.artron_empty", "Artron reserves: empty");
        t.add("dwm.console.artron_full", "Artron reserves already full");
        t.add("dwm.console.artron_use_crystals", "Use Zeiton Crystals to refuel");
        t.add("dwm.console.not_enough_artron", "Not enough artron");
        t.add("dwm.console.refueler", "Refueler");
        t.add("dwm.console.refueler_unavailable", "Refueler unavailable");
        t.add("dwm.console.oxygen_reader", "Oxygen reader");
        t.add("dwm.console.pressure_reader", "Pressure reader");
        t.add("dwm.console.temperature_reader", "Temperature reader");
        t.add("dwm.console.radiation_reader", "Radiation reader");
        t.add("dwm.console.telepathic_circuit", "Telepathic circuit");
        t.add("dwm.console.telepathic_home", "Telepathic circuit locked onto your home");
        t.add("dwm.console.telepathic_spawn", "Telepathic circuit locked onto world spawn");
        t.add("dwm.console.telepathic_unavailable", "Telepathic circuit unavailable");
        t.add("dwm.console.cloak_on", "Cloak engaged");
        t.add("dwm.console.cloak_off", "Cloak disengaged");
        t.add("dwm.console.cloak", "Cloak");
        t.add("dwm.console.cloak_unavailable", "Cloak unavailable");
        t.add("dwm.console.doors_locked", "Doors locked");
        t.add("dwm.console.doors_unlocked", "Doors unlocked");
        t.add("dwm.console.doors_are_locked", "Doors are locked");
        t.add("dwm.console.doors_must_be_closed", "Doors must be closed");
        t.add("dwm.console.door_lock", "Door lock");
        t.add("dwm.console.door_lock_unavailable", "Door lock unavailable");
        t.add("dwm.console.lock_x_on", "X axis locked");
        t.add("dwm.console.lock_x_off", "X axis unlocked");
        t.add("dwm.console.lock_y_on", "Y axis locked");
        t.add("dwm.console.lock_y_off", "Y axis unlocked");
        t.add("dwm.console.lock_z_on", "Z axis locked");
        t.add("dwm.console.lock_z_off", "Z axis unlocked");
        t.add("dwm.console.coordinate_locks", "Coordinate locks");
        t.add("dwm.console.coordinate_lock_unavailable", "Coordinate lock unavailable");
        t.add("dwm.console.ars", "Architectural Reconfiguration");
        t.add("dwm.console.ars_unavailable", "Architectural Reconfiguration unavailable");
        t.add("dwm.command.tardis.rebuild.success", "TARDIS interior rebuilt (%s)");
        t.add("dwm.command.tardis.rebuild.no_owned", "You do not own a TARDIS — enter an unowned TARDIS to claim one");
        t.add("dwm.command.tardis.rebuild.unknown", "Unknown TARDIS: %s");
        t.add("dwm.command.tardis.rebuild.in_flight", "Cannot rebuild interior while the TARDIS is in flight");
        t.add("dwm.command.tardis.rebuild.failed", "Failed to rebuild TARDIS interior");
        t.add("dwm.command.tardis.restore.success", "TARDIS restored at %s %s %s (%s)");
        t.add("dwm.command.tardis.restore.reset", "TARDIS recovered from interrupted travel at %s %s %s (%s)");
        t.add("dwm.command.tardis.restore.present", "Your TARDIS is not lost: it is at %s %s %s (%s)");
        t.add("dwm.command.tardis.restore.no_owned", "You do not own a TARDIS — enter an unowned TARDIS to claim one");
        t.add("dwm.command.tardis.restore.unknown", "Unknown TARDIS: %s");
        t.add("dwm.command.tardis.restore.in_flight", "The TARDIS is in flight — land it from the console");
        t.add("dwm.command.tardis.restore.invalid_landing", "No room for the TARDIS here — try open ground");
        t.add("dwm.command.tardis.claim.success", "Claimed TARDIS (%s)");
        t.add("dwm.command.tardis.claim.already_owner", "You already own this TARDIS (%s)");
        t.add("dwm.command.tardis.claim.already_owns_another", "You already own a TARDIS");
        t.add("dwm.command.tardis.claim.unknown", "Unknown TARDIS: %s");
        t.add("dwm.command.tardis.claim.not_inside", "Stand inside a TARDIS interior to claim it, or pass a UUID");
        t.add("dwm.command.tardis.ars.not_inside", "Stand inside a TARDIS interior to reconfigure it");
        t.add("dwm.command.tardis.room.unknown", "Unknown console room: %s");
        t.add("dwm.ars.unknown_piece", "Unknown room");
        t.add("dwm.ars.invalid_rotation", "Rotation must be 0 to 3");
        t.add("dwm.ars.out_of_bounds", "That does not fit inside the interior");
        t.add("dwm.ars.reserved", "That space is taken by the console room");
        t.add("dwm.ars.occupied", "That space is already taken");
        t.add("dwm.ars.not_connected", "That would not connect to the rest of the TARDIS");
        t.add("dwm.ars.not_enough_artron", "Not enough artron");
        t.add("dwm.ars.no_piece", "There is no room there");
        t.add("dwm.ars.would_disconnect", "Other rooms are only reachable through that one");
        t.add("dwm.ars.no_tardis", "Unknown TARDIS");
        t.add("dwm.ars.no_interior", "The console room has not been generated yet");
        t.add("dwm.ars.missing_structure", "That room's structure is missing");
        t.add("dwm.ars.player_inside", "Someone is still inside");
        t.add("dwm.ars.grown", "Grew %s (%s artron)");
        t.add("dwm.ars.jettisoned", "Jettisoned %s (%s artron returned)");
        t.add("dwm.ars.not_inside_tardis", "Stand inside this TARDIS to reconfigure it");
        t.add("dwm.ars.piece.corridor_straight", "Straight Corridor");
        t.add("dwm.ars.piece.corridor_corner", "Corner Corridor");
        t.add("dwm.ars.piece.corridor_t", "T-Junction Corridor");
        t.add("dwm.ars.piece.corridor_cross", "Crossroads Corridor");
        t.add("dwm.ars.piece.corridor_dead_end", "Dead-End Corridor");
        t.add("dwm.ars.piece.bedroom", "Bedroom");
        t.add("dwm.ars.piece.library", "Library");
        t.add("dwm.ars.piece.ars_chamber", "ARS Chamber");
        t.add("dwm.console_room.first_doctor", "First Doctor");
        t.add("dwm.console_room.toyota", "Toyota");
        t.add("dwm.console_room.changed", "Console room changed to %s");
        t.add("dwm.console_room.already", "The console room is already %s");
        t.add("dwm.console_room.piece_in_the_way", "The %s console room needs more space: jettison the rooms next to it first");
        t.add("dwm.console_room.would_disconnect", "The %s console room would cut off other rooms: jettison those first");
        t.add("dwm.command.battle.started", "Dalek/Thal skirmish started (%s Daleks)");
        t.add("dwm.command.battle.stopped", "Dalek/Thal skirmish ended");
        t.add("dwm.command.battle.already_running", "A Dalek/Thal skirmish is already running");
        t.add("dwm.command.battle.failed", "Could not start a skirmish here (no Thals nearby or no room for Daleks)");
        t.add("dwm.command.battle.none", "No Dalek/Thal skirmish is running");
        t.add("dwm.battle.start", "Daleks are attacking the Thal settlement!");
        t.add("dwm.battle.thals_won", "The Thals have driven off the Daleks.");
        t.add("dwm.battle.daleks_won", "The Thal defenders have fallen.");
        t.add("dwm.battle.ended", "The skirmish is over.");
        t.add("dwm.gui.admin.title", "TARDIS Moderation");
        t.add("dwm.gui.admin.search", "Owner, ID, dimension");
        t.add("dwm.gui.admin.filter.all", "All");
        t.add("dwm.gui.admin.filter.in_flight", "Flying");
        t.add("dwm.gui.admin.filter.unowned", "Unowned");
        t.add("dwm.gui.admin.summary", "%s TARDISes · %s owned · %s in flight");
        t.add("dwm.gui.admin.empty", "No TARDISes yet.");
        t.add("dwm.gui.admin.loading", "Loading…");
        t.add("dwm.gui.admin.tab.overview", "Overview");
        t.add("dwm.gui.admin.tab.history", "History %s/%s");
        t.add("dwm.gui.admin.tab.waypoints", "Waypoints %s/%s");
        t.add("dwm.gui.admin.phase.idle", "Landed");
        t.add("dwm.gui.admin.phase.dematerialising", "Leaving");
        t.add("dwm.gui.admin.phase.in_flight", "In flight");
        t.add("dwm.gui.admin.phase.materialising", "Arriving");
        t.add("dwm.gui.admin.copy_id", "Copy ID");
        t.add("dwm.gui.admin.copied", "Full UUID copied.");
        t.add("dwm.gui.admin.exterior", "Exterior");
        t.add("dwm.gui.admin.last_exterior", "Last exterior");
        t.add("dwm.gui.admin.never_landed", "Never landed");
        t.add("dwm.gui.admin.interior", "Interior plot");
        t.add("dwm.gui.admin.not_built", "Not built");
        t.add("dwm.gui.admin.rooms", "Added rooms: %s");
        t.add("dwm.gui.admin.facing.north", "North");
        t.add("dwm.gui.admin.facing.south", "South");
        t.add("dwm.gui.admin.facing.east", "East");
        t.add("dwm.gui.admin.facing.west", "West");
        t.add("dwm.gui.admin.facing.up", "Up");
        t.add("dwm.gui.admin.facing.down", "Down");
        t.add("dwm.gui.admin.faces", "Faces %s");
        t.add("dwm.gui.admin.previous_page", "<");
        t.add("dwm.gui.admin.next_page", ">");
        t.add("dwm.gui.admin.page", "%s / %s");
        t.add("dwm.gui.admin.no_matches", "No matches");
        t.add("dwm.gui.admin.doors", "Doors");
        t.add("dwm.gui.admin.locked", "Locked");
        t.add("dwm.gui.admin.unlocked", "Unlocked");
        t.add("dwm.gui.admin.cloak", "Cloak");
        t.add("dwm.gui.admin.artron", "Artron");
        t.add("dwm.gui.admin.teleport_exterior", "Go outside");
        t.add("dwm.gui.admin.teleport_interior", "Go inside");
        t.add("dwm.gui.admin.teleport", "Teleport");
        t.add("dwm.gui.admin.delete", "Delete");
        t.add("dwm.gui.admin.no_history", "No departures recorded.");
        t.add("dwm.gui.admin.no_waypoints", "No waypoints saved.");
        t.add("dwm.gui.admin.set_owner", "Set owner");
        t.add("dwm.gui.admin.clear_owner", "Clear owner");
        t.add("dwm.gui.admin.rebuild", "Rebuild room");
        t.add("dwm.gui.admin.player_name", "Player name");
        t.add("dwm.gui.admin.assign", "Assign");
        t.add("dwm.gui.admin.unowned", "Unowned");
        t.add("dwm.gui.admin.unknown_player", "Unknown player");
        t.add("dwm.gui.admin.clear_owner.title", "Clear owner?");
        t.add("dwm.gui.admin.clear_owner.message", "%s loses this TARDIS. The next player without one to walk in will claim it.");
        t.add("dwm.gui.admin.rebuild.title", "Rebuild console room?");
        t.add("dwm.gui.admin.rebuild.message", "%s · %s\nBlocks inside the console room are cleared and replaced. Players standing in it are moved to the entrance. Owner and waypoints are kept.");
        t.add("dwm.gui.admin.delete_waypoint.title", "Delete waypoint?");
        t.add("dwm.gui.admin.delete_waypoint.message", "\"%s\" is removed from this TARDIS. This cannot be undone.");
        t.add("dwm.admin.result.unsafe", "Nowhere safe to stand. Use spectator mode to go anyway.");
        t.add("dwm.admin.result.teleported_nearby", "Teleported to the nearest safe spot.");
        t.add("dwm.admin.result.not_operator", "Only operators can use the TARDIS console");
        t.add("dwm.gui.admin.unavailable_in_flight", "Unavailable while the TARDIS is in flight");
        t.add("dwm.admin.result.teleported", "Teleported.");
        t.add("dwm.admin.result.unknown", "That TARDIS no longer exists.");
        t.add("dwm.admin.result.in_flight", "Not possible while the TARDIS is in flight.");
        t.add("dwm.admin.result.no_exterior", "This TARDIS has never landed.");
        t.add("dwm.admin.result.stale", "That entry changed. Try again.");
        t.add("dwm.admin.result.unknown_dimension", "Unknown dimension: %s");
        t.add("dwm.admin.result.no_interior", "No console room to enter yet.");
        t.add("dwm.admin.result.no_name", "Enter a player name.");
        t.add("dwm.admin.result.unknown_player", "Unknown player: %s");
        t.add("dwm.admin.result.owner_set", "%s now owns this TARDIS.");
        t.add("dwm.admin.result.already_owner", "%s already owns this TARDIS.");
        t.add("dwm.admin.result.owns_another", "%s already owns a TARDIS.");
        t.add("dwm.admin.result.owner_cleared", "Owner cleared.");
        t.add("dwm.admin.result.rebuild_failed", "Could not rebuild the console room.");
        t.add("dwm.admin.result.rebuilt", "Console room rebuilt.");
        t.add("dwm.admin.result.waypoint_deleted", "Waypoint deleted.");
        t.add("dwm.gui.waypoint.title", "Waypoint Selector");
        t.add("dwm.gui.waypoint.save", "Save");
        t.add("dwm.gui.waypoint.rename", "Rename");
        t.add("dwm.gui.waypoint.rename.title", "Rename waypoint");
        t.add("dwm.gui.waypoint.new", "New waypoint");
        t.add("dwm.gui.waypoint.new.ghost", "+ New…");
        t.add("dwm.gui.waypoint.select", "Select");
        t.add("dwm.gui.waypoint.clear", "Clear destination");
        t.add("dwm.gui.waypoint.delete", "Delete");
        t.add("dwm.gui.waypoint.delete.confirm.title", "Delete waypoint?");
        t.add("dwm.gui.waypoint.delete.confirm.message", "Are you sure you want to delete \"%s\"?");
        t.add("dwm.gui.waypoint.edit", "Edit");
        t.add("dwm.gui.waypoint.name", "Waypoint name");
        t.add("dwm.gui.waypoint.confirm", "Confirm");
        t.add("dwm.gui.waypoint.detail.name", "Name");
        t.add("dwm.gui.waypoint.detail.location", "Location");
        t.add("dwm.gui.waypoint.empty", "No waypoints saved");
        t.add("dwm.gui.waypoint.tooltip.destination", "Selected destination");
        t.add("dwm.gui.waypoint.tooltip.at_location", "Current location");
        t.add("dwm.gui.waypoint.tooltip.new", "Save current location as a waypoint");
        t.add("dwm.gui.waypoint.tooltip.new_exists", "A waypoint already exists at this location");
        t.add("dwm.gui.waypoint.tooltip.edit", "Rename waypoint");
        t.add("dwm.gui.waypoint.tooltip.delete", "Delete waypoint");
        t.add("dwm.gui.waypoint.tooltip.select", "Set as destination");
        t.add("dwm.gui.waypoint.tooltip.clear", "Clear destination");
        t.add("dwm.gui.ars.title", "Architectural Reconfiguration");
        t.add("dwm.gui.ars.north", "\u2191 North");
        t.add("dwm.gui.ars.console_room", "Console");
        t.add("dwm.gui.ars.console_doorway", "Console doorway: rooms join the console room here");
        t.add("dwm.gui.ars.entrance", "Entrance");
        t.add("dwm.gui.ars.entrance_tooltip", "Main doors: the way in and out of the TARDIS");
        t.add("dwm.gui.ars.palette", "Room");
        t.add("dwm.gui.ars.size", "Size");
        t.add("dwm.gui.ars.artron_column", "Artron");
        t.add("dwm.gui.ars.footprint", "%s\u00d7%s");
        t.add("dwm.gui.ars.palette_empty", "No rooms available");
        t.add("dwm.gui.ars.artron", "Artron: %s / %s");
        t.add("dwm.gui.ars.artron_free", "Artron: %s / %s (creative: free)");
        t.add("dwm.gui.ars.placing", "Placing: %s");
        t.add("dwm.gui.ars.cost_rotation", "Cost %s artron \u00b7 rotation %s\u00b0");
        t.add("dwm.gui.ars.placing_hint", "Point at the map to place it");
        t.add("dwm.gui.ars.can_grow", "Click to grow it here");
        t.add("dwm.gui.ars.selected", "Selected: %s");
        t.add("dwm.gui.ars.refund", "Jettison refund: %s artron");
        t.add("dwm.gui.ars.can_jettison", "Can be jettisoned");
        t.add("dwm.gui.ars.nothing_selected", "Pick a room to grow, or click a room on the map to select it");
        t.add("dwm.gui.ars.hint", "Click: grow / select \u00b7 Drag/WASD: pan \u00b7 C: centre \u00b7 R: rotate");
        t.add("dwm.gui.ars.cell", "Cell %s, %s");
        t.add("dwm.gui.ars.centre", "Centre");
        t.add("dwm.gui.ars.rotate", "Rotate (R)");
        t.add("dwm.gui.ars.jettison", "Jettison");
        t.add("dwm.gui.ars.choose_room", "Console Room");
        t.add("dwm.gui.ars.back_to_pieces", "Rooms");
        t.add("dwm.gui.ars.rooms", "Console room");
        t.add("dwm.gui.ars.current_room", "Current");
        t.add("dwm.gui.ars.no_room_selected", "Pick the console room to change to");
        t.add("dwm.gui.ars.change_to", "Change to: %s");
        t.add("dwm.gui.ars.room_warning", "Everything built or stored in the current console room will be destroyed. Other rooms stay.");
        t.add("dwm.gui.ars.change_room", "Change Console Room");
        t.add("dwm.gui.ars.room_hint", "Click: pick \u00b7 Drag/WASD: pan \u00b7 C: centre");
        t.add("dwm.gui.ars.confirm_room.title", "Change to the %s console room?");
        t.add("dwm.gui.ars.confirm_room.message", "Everything built or stored in the current console room is destroyed, chests and their contents included. This cannot be undone. Anyone inside is moved to the new entrance.");
        t.add("dwm.gui.ars.confirm_room.yes", "Change Room");
        t.add("dwm.gui.ars.tooltip.choose_room", "Choose a different console room");
        t.add("dwm.gui.ars.tooltip.back_to_pieces", "Back to corridors and rooms");
        t.add("dwm.gui.ars.tooltip.rotate", "Turn the room a quarter turn clockwise");
        t.add("dwm.gui.ars.tooltip.centre", "Pan back to the console room (C)");
        t.add("dwm.gui.ars.tooltip.jettison", "Destroy the selected room and everything in it");
        t.add("dwm.gui.ars.tooltip.jettison_select", "Select a room on the map first");
        t.add("dwm.gui.player_locator.title", "Player Locator");
        t.add("dwm.gui.player_locator.select", "Select");
        t.add("dwm.gui.player_locator.clear", "Clear destination");
        t.add("dwm.gui.player_locator.empty", "No other players online");
        t.add("dwm.gui.player_locator.detail.name", "Name");
        t.add("dwm.gui.player_locator.detail.location", "Location");
        t.add("dwm.gui.player_locator.tooltip.select", "Set as destination");
        t.add("dwm.gui.player_locator.tooltip.clear", "Clear destination");
        t.add("dwm.gui.player_locator.tooltip.destination", "Selected destination");
        t.add("dwm.sonic_screwdriver.subtitle", "Whirring");
        t.add("dwm.tardis_door_close.subtitle", "TARDIS Door Closing");
        t.add("dwm.tardis_door_open.subtitle", "TARDIS Door Opening");
        t.add("dwm.tardis_hum.subtitle", "TARDIS humming");
        t.add("dwm.tardis_dematerialise_loop.subtitle", "TARDIS dematerialising");
        t.add("dwm.tardis_materialise_loop.subtitle", "TARDIS materialising");
        t.add("dwm.tardis_flight_loop.subtitle", "TARDIS in flight");
        t.add("dwm.tardis_materialise_thud.subtitle", "TARDIS landing");
        t.add("dwm.entity.weeping_angel.hurt.subtitle", "Stone statue cracks");
        t.add("dwm.entity.weeping_angel.death.subtitle", "Stone statue crumbles");
        t.add("dwm.entity.weeping_angel.move.subtitle", "Stone grinds");
        t.add("dwm.entity.weeping_angel.displace.subtitle", "Someone is displaced");
        t.add("dwm.entity.broakir.ambient.subtitle", "Broakir squeals");
        t.add("dwm.entity.broakir.hurt.subtitle", "Broakir hurts");
        t.add("dwm.entity.broakir.death.subtitle", "Broakir dies");
        t.add("dwm.entity.flutterwing.ambient.subtitle", "Flutterwing flutters");
        t.add("dwm.entity.flutterwing.hurt.subtitle", "Flutterwing hurts");
        t.add("dwm.entity.flutterwing.death.subtitle", "Flutterwing dies");
        t.add("dwm.entity.mewing_dog.ambient.subtitle", "Mewing Dog mews");
        t.add("dwm.entity.mewing_dog.hurt.subtitle", "Mewing Dog hurts");
        t.add("dwm.entity.mewing_dog.death.subtitle", "Mewing Dog dies");
        t.add("dwm.entity.frostback.ambient.subtitle", "Frostback lows");
        t.add("dwm.entity.frostback.hurt.subtitle", "Frostback hurts");
        t.add("dwm.entity.frostback.death.subtitle", "Frostback dies");
        t.add("dwm.entity.lanternmoth.ambient.subtitle", "Lanternmoth flutters");
        t.add("dwm.entity.lanternmoth.hurt.subtitle", "Lanternmoth hurts");
        t.add("dwm.entity.lanternmoth.death.subtitle", "Lanternmoth dies");
        t.add("dwm.entity.time_lord.ambient.subtitle", "Time Lord murmurs");
        t.add("dwm.entity.time_lord.hurt.subtitle", "Time Lord hurts");
        t.add("dwm.entity.time_lord.death.subtitle", "Time Lord dies");
        t.add("dwm.entity.thal.ambient.subtitle", "Thal murmurs");
        t.add("dwm.entity.thal.hurt.subtitle", "Thal hurts");
        t.add("dwm.entity.thal.death.subtitle", "Thal dies");
        t.add("dwm.entity.mondasian.ambient.subtitle", "Mondasian murmurs");
        t.add("dwm.entity.mondasian.hurt.subtitle", "Mondasian hurts");
        t.add("dwm.entity.mondasian.death.subtitle", "Mondasian dies");
        t.add("dwm.entity.dalek.exterminate.subtitle", "Dalek: Exterminate!");
        t.add("dwm.entity.dalek.ambient.subtitle", "Dalek speaks");
        t.add("dwm.entity.dalek.hurt.subtitle", "Dalek hurts");
        t.add("dwm.entity.dalek.death.subtitle", "Dalek dies");
        t.add("dwm.entity.dalek.shoot.subtitle", "Dalek laser fires");
        t.add("dwm.entity.dalek_mutant.ambient.subtitle", "Dalek mutant squelches");
        t.add("dwm.entity.dalek_mutant.hurt.subtitle", "Dalek mutant hurts");
        t.add("dwm.entity.dalek_mutant.death.subtitle", "Dalek mutant dies");
        t.add("dwm.entity.cyberman.ambient.subtitle", "Cyberman whirs");
        t.add("dwm.entity.cyberman.hurt.subtitle", "Cyberman hurts");
        t.add("dwm.entity.cyberman.death.subtitle", "Cyberman dies");
        t.add("dwm.entity.cyberman.step.subtitle", "Cyberman marches");
        t.add("dwm.entity.cybus_cyberman.zap.subtitle", "Cyberman electrocutes");
        t.add("dwm.entity.cybermaster.shoot.subtitle", "Cybermaster fires");
        t.add("dwm.entity.cybermaster.regenerate.subtitle", "Cybermaster regenerates");
        t.add("dwm.entity.weapons_grade_cyberman.upgrade.subtitle", "Cyberman upgrades");
        t.add("config.dwm.title", "Doctor Who Mod");
        t.add("stat.dwm.sonic_screwdriver_use", "Uses of Sonic Screwdriver");
        t.add("advancements.dwm.root", "Doctor Who");
        t.add("advancements.dwm.root.description", "The heart and story of space and time");
        t.add("advancements.dwm.sonic_screwdriver", "Sonic Screwdriver");
        t.add("advancements.dwm.sonic_screwdriver.description", "Obtain a Sonic Screwdriver");
        t.add("advancements.dwm.sonic_iron_door", "Knock Knock");
        t.add("advancements.dwm.sonic_iron_door.description", "Use a sonic screwdriver on an iron door");
        t.add("advancements.dwm.sonic_cycle_setting", "Change the Setting");
        t.add("advancements.dwm.sonic_cycle_setting.description", "Focus a new field mode, then release sneak to activate it");
        t.add("advancements.dwm.sonic_install_shatter", "Shatter Setting");
        t.add("advancements.dwm.sonic_install_shatter.description", "Craft redstone + glass pane, then use the setting on a sonic");
        t.add("advancements.dwm.sonic_install_prime", "Prime Setting");
        t.add("advancements.dwm.sonic_install_prime.description", "Craft redstone + gunpowder, then use the setting on a sonic");
        t.add("advancements.dwm.sonic_install_disrupt", "Disrupt Setting");
        t.add("advancements.dwm.sonic_install_disrupt.description", "Craft redstone + slimeball, then use the setting on a sonic");
        t.add("advancements.dwm.sonic_install_shear", "Shear Setting");
        t.add("advancements.dwm.sonic_install_shear.description", "Craft redstone + iron nugget, then use the setting on a sonic");
        t.add("advancements.dwm.sonic_shatter", "Through the Glass");
        t.add("advancements.dwm.sonic_shatter.description", "Shatter glass with the Shatter setting selected");
        t.add("advancements.dwm.sonic_prime", "Three Two One");
        t.add("advancements.dwm.sonic_prime.description", "Prime TNT with the Prime setting selected");
        t.add("advancements.dwm.sonic_disrupt", "Unstable Structure");
        t.add("advancements.dwm.sonic_disrupt.description", "Disrupt a slime with the Disrupt setting selected");
        t.add("advancements.dwm.sonic_shear", "A Close Shave");
        t.add("advancements.dwm.sonic_shear.description", "Shear a sheep with the Shear setting selected");
        t.add("advancements.dwm.sonic_all_settings", "All Settings");
        t.add("advancements.dwm.sonic_all_settings.description", "Install Shatter, Prime, Disrupt, and Shear");
        t.add("advancements.dwm.sonic_ping", "TARDIS Located");
        t.add("advancements.dwm.sonic_ping.description", "Ping your cloaked TARDIS from the field");
        t.add("advancements.dwm.find_tardis", "Police Box");
        t.add("advancements.dwm.find_tardis.description", "Find a TARDIS");
        t.add("advancements.dwm.claim_tardis", "This TARDIS is Yours");
        t.add("advancements.dwm.claim_tardis.description", "Step inside and claim it");
        t.add("advancements.dwm.first_hop", "A Short Hop");
        t.add("advancements.dwm.first_hop.description", "Take a same-world flight");
        t.add("advancements.dwm.bind_key", "Spare Key");
        t.add("advancements.dwm.bind_key.description", "Bind a TARDIS key to your ship");
        t.add("advancements.dwm.first_refuel", "Top Up");
        t.add("advancements.dwm.first_refuel.description", "Feed Zeiton Crystals into the refueler");
        t.add("advancements.dwm.first_circuit", "Spare Parts");
        t.add("advancements.dwm.first_circuit.description", "Fit a circuit into the console");
        t.add("advancements.dwm.first_other_world", "Other Worlds");
        t.add("advancements.dwm.first_other_world.description", "Materialise in another dimension");
        t.add("advancements.dwm.first_gallifrey", "Homeworld");
        t.add("advancements.dwm.first_gallifrey.description", "Land on Gallifrey");
        t.add("dwm.tt_capsule", "TT Capsule");
        t.add("dwm.first_doctor_box", "First Doctor Box");
        t.add("dwm.second_doctor_box", "Second Doctor Box");
        t.add("dwm.third_doctor_box", "Third Doctor Box");
        t.add("dwm.fourth_doctor_box", "Fourth Doctor Box");
        t.add("dwm.fifth_doctor_box", "Fifth Doctor Box");
        t.add("dwm.sixth_doctor_box", "Sixth Doctor Box");
        t.add("dwm.seventh_doctor_box", "Seventh Doctor Box");
        t.add("dwm.tardis_2005", "2005 TARDIS Exterior");
        t.add("dwm.tardis_2010", "2010 TARDIS Exterior");
        t.add("dwm.tardis_2014", "2014 TARDIS Exterior");
        t.add("dwm.tardis_2018", "2018 TARDIS Exterior");
        t.add("dwm.gui.no_more_variants", "No more variants");
        t.add("dwm.config.option.chameleon_gui", "Enable Chameleon GUI");
        t.add("dwm.config.option.enable_door_portals", "Door portals (BOTI / SOTO)");
        t.add("dwm.config.option.enable_door_portals.tooltip", "Show doorway previews through open exterior and interior doors using the shared portal renderer. Disabled on Fabulous graphics or when order-independent transparency is on.");
        t.add("dwm.config.option.show_portal_perf_debug", "Portal performance debug HUD");
        t.add("dwm.config.option.show_portal_perf_debug.tooltip", "Show an F3-style on-screen overlay with shared portal pipeline stage timings (BOTI and SOTO). Enable only while profiling.");
        t.add("dwm.config.category.experimental", "Experimental");
    }

    private static void addItem(TranslationBuilder t, Item item, String name) {
        t.add(item, name);
    }

    private static void addBlockItem(TranslationBuilder t, Block block, String name) {
        t.add(block.asItem(), name);
    }

    private static void addBlockAndItem(TranslationBuilder t, Block block, String name) {
        t.add(block, name);
        t.add(block.asItem(), name);
    }
}

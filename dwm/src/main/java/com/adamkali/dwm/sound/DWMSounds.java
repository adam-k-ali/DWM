package com.adamkali.dwm.sound;

import com.adamkali.dwm.DWMReference;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class DWMSounds {
    public static final SoundEvent SONIC_SCREWDRIVER = register("sonic_screwdriver");
    public static final SoundEvent TARDIS_DOOR_CLOSE = register("tardis_door_close");
    public static final SoundEvent TARDIS_DOOR_OPEN = register("tardis_door_open");
    public static final SoundEvent TARDIS_HUM = register("tardis_hum");
    public static final SoundEvent TARDIS_DEMATERIALISE_LOOP = register("tardis_dematerialise_loop");
    public static final SoundEvent TARDIS_MATERIALISE_LOOP = register("tardis_materialise_loop");
    public static final SoundEvent TARDIS_FLIGHT_LOOP = register("tardis_flight_loop");
    public static final SoundEvent TARDIS_MATERIALISE_THUD = register("tardis_materialise_thud");
    public static final SoundEvent BROAKIR_AMBIENT = register("entity.broakir.ambient");
    public static final SoundEvent BROAKIR_HURT = register("entity.broakir.hurt");
    public static final SoundEvent BROAKIR_DEATH = register("entity.broakir.death");
    public static final SoundEvent BROAKIR_STEP = register("entity.broakir.step");
    public static final SoundEvent FLUTTERWING_AMBIENT = register("entity.flutterwing.ambient");
    public static final SoundEvent FLUTTERWING_HURT = register("entity.flutterwing.hurt");
    public static final SoundEvent FLUTTERWING_DEATH = register("entity.flutterwing.death");
    public static final SoundEvent MEWING_DOG_AMBIENT = register("entity.mewing_dog.ambient");
    public static final SoundEvent MEWING_DOG_HURT = register("entity.mewing_dog.hurt");
    public static final SoundEvent MEWING_DOG_DEATH = register("entity.mewing_dog.death");
    public static final SoundEvent MEWING_DOG_STEP = register("entity.mewing_dog.step");
    public static final SoundEvent FROSTBACK_AMBIENT = register("entity.frostback.ambient");
    public static final SoundEvent FROSTBACK_HURT = register("entity.frostback.hurt");
    public static final SoundEvent FROSTBACK_DEATH = register("entity.frostback.death");
    public static final SoundEvent FROSTBACK_STEP = register("entity.frostback.step");
    public static final SoundEvent LANTERNMOTH_AMBIENT = register("entity.lanternmoth.ambient");
    public static final SoundEvent LANTERNMOTH_HURT = register("entity.lanternmoth.hurt");
    public static final SoundEvent LANTERNMOTH_DEATH = register("entity.lanternmoth.death");
    public static final SoundEvent TIME_LORD_AMBIENT = register("entity.time_lord.ambient");
    public static final SoundEvent TIME_LORD_HURT = register("entity.time_lord.hurt");
    public static final SoundEvent TIME_LORD_DEATH = register("entity.time_lord.death");
    public static final SoundEvent THAL_AMBIENT = register("entity.thal.ambient");
    public static final SoundEvent THAL_HURT = register("entity.thal.hurt");
    public static final SoundEvent THAL_DEATH = register("entity.thal.death");
    public static final SoundEvent MONDASIAN_AMBIENT = register("entity.mondasian.ambient");
    public static final SoundEvent MONDASIAN_HURT = register("entity.mondasian.hurt");
    public static final SoundEvent MONDASIAN_DEATH = register("entity.mondasian.death");
    public static final SoundEvent DALEK_EXTERMINATE = register("entity.dalek.exterminate");
    public static final SoundEvent DALEK_AMBIENT = register("entity.dalek.ambient");
    public static final SoundEvent DALEK_HURT = register("entity.dalek.hurt");
    public static final SoundEvent DALEK_DEATH = register("entity.dalek.death");
    public static final SoundEvent DALEK_SHOOT = register("entity.dalek.shoot");
    public static final SoundEvent DALEK_MUTANT_AMBIENT = register("entity.dalek_mutant.ambient");
    public static final SoundEvent DALEK_MUTANT_HURT = register("entity.dalek_mutant.hurt");
    public static final SoundEvent DALEK_MUTANT_DEATH = register("entity.dalek_mutant.death");
    public static final SoundEvent CYBERMAN_AMBIENT = register("entity.cyberman.ambient");
    public static final SoundEvent CYBERMAN_HURT = register("entity.cyberman.hurt");
    public static final SoundEvent CYBERMAN_DEATH = register("entity.cyberman.death");
    public static final SoundEvent CYBERMAN_STEP = register("entity.cyberman.step");
    public static final SoundEvent CYBUS_CYBERMAN_ZAP = register("entity.cybus_cyberman.zap");
    public static final SoundEvent CYBERMASTER_SHOOT = register("entity.cybermaster.shoot");
    public static final SoundEvent CYBERMASTER_REGENERATE = register("entity.cybermaster.regenerate");
    public static final SoundEvent WEAPONS_GRADE_CYBERMAN_UPGRADE = register("entity.weapons_grade_cyberman.upgrade");
    public static final SoundEvent WEEPING_ANGEL_HURT = register("entity.weeping_angel.hurt");
    public static final SoundEvent WEEPING_ANGEL_DEATH = register("entity.weeping_angel.death");
    public static final SoundEvent WEEPING_ANGEL_MOVE = register("entity.weeping_angel.move");
    public static final SoundEvent WEEPING_ANGEL_DISPLACE = register("entity.weeping_angel.displace");

    public static void initialize() {
    }

    private static SoundEvent register(String id) {
        Identifier identifier = Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, id);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, identifier, SoundEvent.createVariableRangeEvent(identifier));
    }
}

package com.adamkali.dwm.model.json;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.resources.Identifier;

/**
 * Registers a {@link ModelLayerLocation} whose mesh is loaded from
 * {@code assets/<ns>/models/entity/<path>.json}. A missing or malformed file, or one that declares
 * no {@code texture}, fails the model reload with an error naming the model; there is no built-in
 * fallback. The file's {@code texture} is recorded in {@link EntityModelTextures}, and its
 * {@code animation} in {@link EntityModelAnimations}.
 */
public final class JsonEntityModelLayers {
    private JsonEntityModelLayers() {
    }

    public static void register(ModelLayerLocation location) {
        ModelLayerRegistry.registerModelLayer(location, () -> load(location.model()));
    }

    /**
     * Like {@link #register}, plus a sibling {@link EntityModelEmissive#emissiveLayer emissive} layer
     * holding only the cubes marked {@code "emissive": true}, for {@code EmissiveModelLayer}.
     */
    public static void registerWithEmissive(ModelLayerLocation location) {
        register(location);
        ModelLayerRegistry.registerModelLayer(
                EntityModelEmissive.emissiveLayer(location), () -> loadEmissive(location.model()));
    }

    /** Registers the four slot layers of an armor set; each loads like {@link #register}. */
    public static void registerArmor(ArmorModelSet<ModelLayerLocation> locations) {
        ModelLayerRegistry.registerArmorModelLayers(locations, () -> locations.map(location -> load(location.model())));
    }

    static LayerDefinition load(Identifier modelId) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getResourceManager() == null) {
            throw new IllegalStateException("Cannot load entity model " + modelId + ": no resource manager");
        }
        try {
            EntityModelJson.LoadedModel loaded = EntityModelJson.loadWithTexture(minecraft.getResourceManager(), modelId);
            EntityModelTextures.put(modelId, loaded.texture());
            EntityModelAnimations.put(modelId, loaded.animation());
            EntityModelEmissive.put(modelId, loaded.hasEmissive());
            return loaded.definition();
        } catch (RuntimeException e) {
            EntityModelTextures.remove(modelId);
            EntityModelAnimations.remove(modelId);
            EntityModelEmissive.remove(modelId);
            throw e;
        }
    }

    static LayerDefinition loadEmissive(Identifier modelId) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getResourceManager() == null) {
            throw new IllegalStateException("Cannot load entity model " + modelId + ": no resource manager");
        }
        return EntityModelJson.loadEmissive(minecraft.getResourceManager(), modelId);
    }
}

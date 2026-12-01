package com.adamkali.dwm.model.json;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Whether each JSON-backed model layer declares any {@code emissive} cube, recorded when the layer
 * loads (like {@link EntityModelTextures}) so renderers can skip the glow pass for models without one.
 */
public final class EntityModelEmissive {
    private static final Map<Identifier, Boolean> EMISSIVE = new ConcurrentHashMap<>();

    private EntityModelEmissive() {
    }

    static void put(Identifier modelId, boolean hasEmissive) {
        EMISSIVE.put(modelId, hasEmissive);
    }

    static void remove(Identifier modelId) {
        EMISSIVE.remove(modelId);
    }

    /** False when the layer has no emissive cubes (or has not been loaded). */
    public static boolean has(ModelLayerLocation layer) {
        return EMISSIVE.getOrDefault(layer.model(), false);
    }

    /** The sibling layer that holds only {@code layer}'s emissive cubes. */
    public static ModelLayerLocation emissiveLayer(ModelLayerLocation layer) {
        return new ModelLayerLocation(layer.model(), "emissive");
    }
}

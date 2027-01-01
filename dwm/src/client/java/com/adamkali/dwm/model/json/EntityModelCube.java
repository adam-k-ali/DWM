package com.adamkali.dwm.model.json;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * One {@code addBox} cuboid on a part. {@code emissive} cubes are also drawn full-bright by
 * renderers that opt in (see {@code EmissiveModelLayer}). {@code uvScale} (default 1) shrinks the cube's unfolded
 * box-UV footprint by that factor and scales {@code uv} the same way, so with a large scale every face samples
 * one texel (a flat-colour cube) and {@code uv = texel position in model px x scale}.
 */
public record EntityModelCube(
        EntityModelUv uv,
        EntityModelVec3 origin,
        EntityModelVec3 size,
        float inflate,
        boolean mirror,
        boolean emissive,
        float uvScale
) {
    public static final Codec<EntityModelCube> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            EntityModelUv.CODEC.fieldOf("uv").forGetter(EntityModelCube::uv),
            EntityModelVec3.CODEC.fieldOf("origin").forGetter(EntityModelCube::origin),
            EntityModelVec3.CODEC.fieldOf("size").forGetter(EntityModelCube::size),
            Codec.FLOAT.optionalFieldOf("inflate", 0.0F).forGetter(EntityModelCube::inflate),
            Codec.BOOL.optionalFieldOf("mirror", false).forGetter(EntityModelCube::mirror),
            Codec.BOOL.optionalFieldOf("emissive", false).forGetter(EntityModelCube::emissive),
            Codec.FLOAT.optionalFieldOf("uv_scale", 1.0F).forGetter(EntityModelCube::uvScale)
    ).apply(instance, EntityModelCube::new));
}

package com.adamkali.dwm.model.json;

import com.adamkali.dwm.model.json.anim.EntityAnimation;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Parses DWM entity-model JSON and bakes vanilla {@link LayerDefinition} meshes.
 */
public final class EntityModelJson {
    public static final Codec<EntityModelFile> CODEC = EntityModelFile.CODEC;

    private EntityModelJson() {
    }

    public static EntityModelFile parse(JsonElement json) {
        return CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
    }

    public static EntityModelFile parse(String json) {
        return parse(JsonParser.parseString(json));
    }

    /**
     * Walks {@code parent} references. Child {@code texture} and texture size
     * overlay the parent; child {@code parts} replace same-named parent parts and append new ones.
     */
    public static EntityModelFile resolveParents(
            Function<Identifier, EntityModelFile> loader,
            EntityModelFile file
    ) {
        return resolveParents(loader, file, new LinkedHashSet<>());
    }

    public static LayerDefinition toLayerDefinition(EntityModelFile file) {
        return bake(file, false);
    }

    /**
     * Same part hierarchy and poses as {@link #toLayerDefinition} but holding only the {@code emissive}
     * cubes, so the file's animation bindings still resolve every part.
     */
    public static LayerDefinition toEmissiveLayerDefinition(EntityModelFile file) {
        return bake(file, true);
    }

    /** Whether any cube of the (parent-resolved) file is {@code emissive}. */
    public static boolean hasEmissiveCubes(EntityModelFile file) {
        return file.parts().stream().anyMatch(EntityModelJson::hasEmissiveCubes);
    }

    private static boolean hasEmissiveCubes(EntityModelPart part) {
        return part.cubes().stream().anyMatch(EntityModelCube::emissive)
                || part.children().stream().anyMatch(EntityModelJson::hasEmissiveCubes);
    }

    private static LayerDefinition bake(EntityModelFile file, boolean emissiveOnly) {
        if (file.parent().isPresent()) {
            throw new IllegalArgumentException("parent must be resolved before baking");
        }
        int width = file.textureWidth().orElseThrow(
                () -> new IllegalArgumentException("texture_width is required"));
        int height = file.textureHeight().orElseThrow(
                () -> new IllegalArgumentException("texture_height is required"));
        if (file.parts().isEmpty()) {
            throw new IllegalArgumentException("entity model has no parts");
        }
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        for (EntityModelPart part : file.parts()) {
            addPart(root, part, emissiveOnly);
        }
        return LayerDefinition.create(mesh, width, height);
    }

    /**
     * Loads {@code assets/<ns>/models/entity/<path>.json} from the classpath (mod jar; unit tests add
     * {@code src/client/resources} to the test classpath).
     */
    public static LayerDefinition loadClasspath(Identifier modelId) {
        return toLayerDefinition(loadClasspathFile(modelId));
    }

    /**
     * Resolved (parent-free) file from the classpath; used to check metadata such as {@code texture}.
     */
    public static EntityModelFile loadClasspathFile(Identifier modelId) {
        return loadFile(modelId, EntityModelJson::readClasspath, new LinkedHashSet<>());
    }

    /**
     * Loads the mesh only from a resource pack tree so packs can override registered meshes; does not
     * check or record {@code texture} (see {@link #loadWithTexture}).
     */
    public static LayerDefinition load(ResourceManager resources, Identifier modelId) {
        try {
            return toLayerDefinition(resolve(resources, modelId));
        } catch (RuntimeException e) {
            throw loadFailure(modelId, e);
        }
    }

    /** Bakes only the {@code emissive} cubes of a pack-overridable model; see {@link #toEmissiveLayerDefinition}. */
    public static LayerDefinition loadEmissive(ResourceManager resources, Identifier modelId) {
        try {
            return toEmissiveLayerDefinition(resolve(resources, modelId));
        } catch (RuntimeException e) {
            throw loadFailure(modelId, e);
        }
    }

    /**
     * Pack-overridable bake that also resolves the required {@code texture}; errors name the model
     * and resource. Prefer this over {@link #load} when the texture must be recorded.
     */
    public static LoadedModel loadWithTexture(ResourceManager resources, Identifier modelId) {
        try {
            EntityModelFile file = resolve(resources, modelId);
            Identifier texture = EntityModelTextures.requireTexture(modelId, file);
            return new LoadedModel(toLayerDefinition(file), texture, file.animation(), hasEmissiveCubes(file));
        } catch (RuntimeException e) {
            throw loadFailure(modelId, e);
        }
    }

    /** A baked layer plus the atlas texture and animation its JSON declares. */
    public record LoadedModel(
            LayerDefinition definition, Identifier texture, EntityAnimation animation, boolean hasEmissive) {
    }

    static IllegalStateException loadFailure(Identifier modelId, RuntimeException cause) {
        return new IllegalStateException(
                "Failed to load entity model " + modelId + " (" + toResourceId(modelId) + "): " + cause.getMessage(),
                cause
        );
    }

    private static EntityModelFile resolve(ResourceManager resources, Identifier modelId) {
        return loadFile(modelId, id -> readResource(resources, toResourceId(id)), new LinkedHashSet<>());
    }

    public static Identifier toResourceId(Identifier modelId) {
        String path = modelId.getPath();
        if (path.startsWith("entity/")) {
            return Identifier.fromNamespaceAndPath(modelId.getNamespace(), "models/" + path + ".json");
        }
        return Identifier.fromNamespaceAndPath(
                modelId.getNamespace(),
                "models/entity/" + path + ".json"
        );
    }

    private static EntityModelFile loadFile(
            Identifier modelId,
            Function<Identifier, EntityModelFile> loader,
            Set<Identifier> visiting
    ) {
        if (!visiting.add(modelId)) {
            throw new IllegalArgumentException("cyclic entity model parent: " + visiting + " -> " + modelId);
        }
        EntityModelFile file = loader.apply(modelId);
        return resolveParents(loader, file, visiting);
    }

    private static EntityModelFile resolveParents(
            Function<Identifier, EntityModelFile> loader,
            EntityModelFile file,
            Set<Identifier> visiting
    ) {
        Optional<Identifier> parentId = file.parent();
        if (parentId.isEmpty()) {
            return file;
        }
        EntityModelFile parent = loadFile(parentId.get(), loader, visiting);
        return overlay(parent, file);
    }

    static EntityModelFile overlay(EntityModelFile parent, EntityModelFile child) {
        return new EntityModelFile(
                Optional.empty(),
                child.textureWidth().or(parent::textureWidth),
                child.textureHeight().or(parent::textureHeight),
                child.texture().or(parent::texture),
                mergeParts(parent.parts(), child.parts()),
                parent.animation().overlay(child.animation())
        );
    }

    /** Child parts replace same-named parent parts in place; new names are appended. */
    private static List<EntityModelPart> mergeParts(List<EntityModelPart> parent, List<EntityModelPart> child) {
        if (child.isEmpty()) {
            return parent;
        }
        Map<String, EntityModelPart> overrides = new LinkedHashMap<>();
        child.forEach(part -> overrides.put(part.name(), part));
        List<EntityModelPart> merged = new ArrayList<>();
        for (EntityModelPart part : parent) {
            EntityModelPart override = overrides.remove(part.name());
            merged.add(override != null ? override : part);
        }
        merged.addAll(overrides.values());
        return merged;
    }

    private static EntityModelFile readClasspath(Identifier modelId) {
        Identifier resourceId = toResourceId(modelId);
        String classpath = "assets/" + resourceId.getNamespace() + "/" + resourceId.getPath();
        try (InputStream stream = EntityModelJson.class.getClassLoader().getResourceAsStream(classpath)) {
            if (stream == null) {
                throw new IllegalArgumentException("Missing entity model: " + resourceId);
            }
            return parseStream(stream, resourceId);
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to read entity model: " + resourceId, e);
        }
    }

    private static EntityModelFile readResource(ResourceManager resources, Identifier resourceId) {
        Optional<Resource> resource = resources.getResource(resourceId);
        if (resource.isEmpty()) {
            throw new IllegalArgumentException("Missing entity model: " + resourceId);
        }
        try (InputStream stream = resource.get().open()) {
            return parseStream(stream, resourceId);
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to read entity model: " + resourceId, e);
        }
    }

    private static EntityModelFile parseStream(InputStream stream, Identifier resourceId) {
        try {
            return parse(JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)));
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Invalid entity model " + resourceId + ": " + e.getMessage(), e);
        }
    }

    private static void addPart(PartDefinition parent, EntityModelPart part, boolean emissiveOnly) {
        CubeListBuilder cubes = CubeListBuilder.create();
        for (EntityModelCube cube : part.cubes()) {
            if (emissiveOnly && !cube.emissive()) {
                continue;
            }
            cubes.texOffs(cube.uv().u(), cube.uv().v());
            if (cube.mirror()) {
                cubes.mirror();
            }
            EntityModelVec3 origin = cube.origin();
            EntityModelVec3 size = cube.size();
            cubes.addBox(
                    origin.x(),
                    origin.y(),
                    origin.z(),
                    size.x(),
                    size.y(),
                    size.z(),
                    new CubeDeformation(cube.inflate()),
                    cube.uvScale(),
                    cube.uvScale()
            );
            if (cube.mirror()) {
                cubes.mirror(false);
            }
        }
        if (parent.getChild(part.name()) != null) {
            throw new IllegalArgumentException("duplicate part name among siblings: " + part.name());
        }
        PartDefinition child = parent.addOrReplaceChild(part.name(), cubes, toPartPose(part));
        for (EntityModelPart nested : part.children()) {
            addPart(child, nested, emissiveOnly);
        }
    }

    static PartPose toPartPose(EntityModelPart part) {
        EntityModelVec3 pivot = part.pivot();
        EntityModelVec3 rotation = part.rotation();
        if (rotation.isZero()) {
            if (pivot.isZero()) {
                return PartPose.ZERO;
            }
            return PartPose.offset(pivot.x(), pivot.y(), pivot.z());
        }
        return PartPose.offsetAndRotation(
                pivot.x(),
                pivot.y(),
                pivot.z(),
                (float) Math.toRadians(rotation.x()),
                (float) Math.toRadians(rotation.y()),
                (float) Math.toRadians(rotation.z())
        );
    }
}

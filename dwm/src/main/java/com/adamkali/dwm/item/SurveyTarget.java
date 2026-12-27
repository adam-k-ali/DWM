package com.adamkali.dwm.item;

import com.adamkali.dwm.block.DWMBlockTags;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import io.netty.buffer.ByteBuf;

/** What the sonic Survey setting outlines, and in which colour. The first entry whose tag matches wins. */
public enum SurveyTarget {
    ZEITON(DWMBlockTags.ZEITON_ORES, 0x2BE49A),
    AZBANTIUM(DWMBlockTags.AZBANTIUM_ORES, 0xE4F4F0),
    DALEKANIUM(DWMBlockTags.DALEKANIUM_ORES, 0xB6924E),
    COAL(DWMBlockTags.COAL_ORES, 0x6B7078),
    IRON(vanilla("iron_ores"), 0xD8AF93),
    COPPER(vanilla("copper_ores"), 0xE77C56),
    GOLD(vanilla("gold_ores"), 0xFFCF3A),
    REDSTONE(vanilla("redstone_ores"), 0xFF3B30),
    LAPIS(vanilla("lapis_ores"), 0x4A78F0),
    EMERALD(vanilla("emerald_ores"), 0x17DD62),
    DIAMOND(DWMBlockTags.DIAMOND_ORES, 0x5BE8F0),
    /** Quartz, ancient debris and ores other mods add to the common tag. */
    OTHER_ORE(ConventionalBlockTags.ORES, 0xC9B8E8),
    CHEST(ConventionalBlockTags.CHESTS, 0xE08B3A);

    public static final StreamCodec<ByteBuf, SurveyTarget> STREAM_CODEC = ByteBufCodecs.idMapper(
            ByIdMap.continuous(SurveyTarget::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO),
            SurveyTarget::ordinal);

    private final TagKey<Block> tag;
    private final int color;

    SurveyTarget(TagKey<Block> tag, int color) {
        this.tag = tag;
        this.color = color;
    }

    /** Outline colour as 0xRRGGBB. */
    public int color() {
        return color;
    }

    public static @Nullable SurveyTarget of(BlockState state) {
        if (state.isAir()) {
            return null;
        }
        for (SurveyTarget target : values()) {
            if (state.is(target.tag)) {
                return target;
            }
        }
        return null;
    }

    private static TagKey<Block> vanilla(String path) {
        return TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(path));
    }
}

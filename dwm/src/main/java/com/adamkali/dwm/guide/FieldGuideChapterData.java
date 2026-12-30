package com.adamkali.dwm.guide;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;

/**
 * Datapack chapter entry under {@code data/<ns>/guide/chapter/}. {@code icon} is the item id shown on the chapter tab.
 */
public record FieldGuideChapterData(
        FieldGuideIdRef chapter,
        String titleKey,
        Optional<Identifier> icon,
        List<FieldGuideIdRef> pages
) {
    public static final Codec<FieldGuideChapterData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            FieldGuideIdRef.CODEC.fieldOf("chapter").forGetter(FieldGuideChapterData::chapter),
            Codec.STRING.fieldOf("titleKey").forGetter(FieldGuideChapterData::titleKey),
            Identifier.CODEC.optionalFieldOf("icon").forGetter(FieldGuideChapterData::icon),
            FieldGuideIdRef.CODEC.listOf().fieldOf("pages").forGetter(FieldGuideChapterData::pages)
    ).apply(instance, FieldGuideChapterData::new));

    public FieldGuideChapterData {
        pages = List.copyOf(pages);
    }
}

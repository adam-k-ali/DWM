package com.adamkali.dwm.guide;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;

/**
 * Datapack page entry under {@code data/<ns>/guide/page/}. {@code icon} is the item id shown in topic lists;
 * {@code seeAlso} links to related pages.
 */
public record FieldGuidePageData(
        FieldGuideIdRef page,
        Optional<Identifier> icon,
        List<FieldGuideIdRef> seeAlso,
        List<FieldGuideContent> content
) {
    public static final Codec<FieldGuidePageData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            FieldGuideIdRef.CODEC.fieldOf("page").forGetter(FieldGuidePageData::page),
            Identifier.CODEC.optionalFieldOf("icon").forGetter(FieldGuidePageData::icon),
            FieldGuideIdRef.CODEC.listOf().optionalFieldOf("seeAlso", List.of()).forGetter(FieldGuidePageData::seeAlso),
            FieldGuideContent.CODEC.listOf().fieldOf("content").forGetter(FieldGuidePageData::content)
    ).apply(instance, FieldGuidePageData::new));

    public FieldGuidePageData {
        seeAlso = List.copyOf(seeAlso);
        content = List.copyOf(content);
    }

    public long textBlockCount() {
        return content.stream().filter(FieldGuideContent.Text.class::isInstance).count();
    }
}

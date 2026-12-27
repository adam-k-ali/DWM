package com.adamkali.dwm.guide;

import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;

public record FieldGuideChapter(Identifier id, String titleKey, Optional<Identifier> icon, List<FieldGuidePage> pages) {
    public FieldGuideChapter {
        pages = List.copyOf(pages);
    }
}

package com.adamkali.dwm.render.state;

import com.adamkali.dwm.entity.WeepingAngelVariant;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WeepingAngelRenderState extends LivingEntityRenderState {
    public WeepingAngelVariant variant = WeepingAngelVariant.LIMESTONE;
    /** Pose blend, 0 = rest pose, 1 = arms out. */
    public float reach;
}

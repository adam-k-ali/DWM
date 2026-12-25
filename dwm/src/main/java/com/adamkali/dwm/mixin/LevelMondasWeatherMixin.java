package com.adamkali.dwm.mixin;

import com.adamkali.dwm.world.MondasDimensions;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mondas has no weather. Rain is shared by every world with an open sky, and it hides all stars; vanilla
 * exempts only the End, by its key, and offers no dimension setting for it.
 */
@Mixin(Level.class)
abstract class LevelMondasWeatherMixin {
    @Inject(method = "canHaveWeather", at = @At("HEAD"), cancellable = true)
    private void dwm$noWeatherOnMondas(CallbackInfoReturnable<Boolean> cir) {
        if (MondasDimensions.isMondasWorld((Level) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}

package com.igorir3.sbwconfigure.mixin;

import com.igorir3.sbwconfigure.config;

import com.atsuishio.superbwarfare.world.phys.ExtendedEntityRayTraceResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ExtendedEntityRayTraceResult.class, remap = false)
public class HeadshotMixin {

    @Inject(method = "isHeadshot", at = @At("HEAD"), cancellable = true)
    private void sbwconfigure$ignoreHeadshot(CallbackInfoReturnable<Boolean> cir) {
        if (!config.IGNORE_HEADSHOTS.get()) {return;}
        cir.setReturnValue(false);
    }
}

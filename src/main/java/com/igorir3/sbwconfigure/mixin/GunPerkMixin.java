package com.igorir3.sbwconfigure.mixin;

import com.igorir3.sbwconfigure.config;

import com.atsuishio.superbwarfare.data.gun.GunData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.nbt.CompoundTag;

@Mixin(value = GunData.class, remap = false)
public abstract class GunPerkMixin {

    @Inject(method = "perk", at = @At("HEAD"), cancellable = true)
    private void sbwconfigure$hidePerkTag(CallbackInfoReturnable<CompoundTag> cir) {
        if (!config.IGNORE_GUN_PERKS.get()) {return;}

        cir.setReturnValue(new CompoundTag());
    }
}
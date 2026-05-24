package com.igorir3.sbwconfigure.mixin;

import com.igorir3.sbwconfigure.vehicle.VehicleDamageModifierPatcher;
import com.igorir3.sbwconfigure.config;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify;

import net.minecraft.world.damagesource.DamageSource;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DamageModifier.class, remap = false)
public abstract class VehicleDataMixin
{
    @Shadow
    public abstract List<DamageModify> toList();

    @Inject(method = "match", at = @At("HEAD"), cancellable = true)
    private void sbwconfigure$patchDamageModifiers(
            DamageSource source,
            CallbackInfoReturnable<List<DamageModify>> cir)
    {
        //System.out.println("[SBW Addon] DamageModifier.match patched");

        if (!config.ENABLE_VEHICLE_DAMAGE_MODIFIERS.get()) {return;}

        List<DamageModify> patched = VehicleDamageModifierPatcher.patchList(this.toList());

        cir.setReturnValue(
                patched.stream()
                        .filter(modify -> modify.match(source))
                        .toList());
    }
}
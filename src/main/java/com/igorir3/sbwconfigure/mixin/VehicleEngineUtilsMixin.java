package com.igorir3.sbwconfigure.mixin;

import com.igorir3.sbwconfigure.config;

import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;

import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = VehicleEngineUtils.class, remap = false)
public class VehicleEngineUtilsMixin
{
    @Inject(method = "findNearestLandingPos", at = @At("HEAD"), cancellable = true)
    private static void sbwconfigure$disableLandingSearch(
            VehicleEntity entity,
            int radius,
            CallbackInfoReturnable<Vec3> cir)
    {
        if (config.DISABLE_AUTO_LANDING_SEARCH.get()) {cir.setReturnValue(null);}
    }
}

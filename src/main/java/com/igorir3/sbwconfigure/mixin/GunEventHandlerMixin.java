package com.igorir3.sbwconfigure.mixin;

import com.igorir3.sbwconfigure.config;
import com.igorir3.sbwconfigure.PlayerGunHeat;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.event.GunEventHandler;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GunEventHandler.class, remap = false)
public class GunEventHandlerMixin {

    @Inject(method = "gunTick", at = @At("HEAD"))
    private static void sbwconfigure$pushGlobalHeatToGun(
            @Nullable Entity shooter,
            @NotNull GunData data,
            boolean inMainHand,
            CallbackInfo ci)
    {
        if (!config.ENABLE_GLOBAL_PLAYER_HEAT.get()) {return;}
        if (!inMainHand || !(shooter instanceof Player player)) {return;}

        PlayerGunHeat.pushToGun(player, data);
        PlayerGunHeat.saveCoolingProfile(player, data);
    }

    @Inject(method = "gunTick", at = @At("RETURN"))
    private static void sbwconfigure$pullGlobalHeatFromGun(
            @Nullable Entity shooter,
            @NotNull GunData data,
            boolean inMainHand,
            CallbackInfo ci)
    {
        if (!config.ENABLE_GLOBAL_PLAYER_HEAT.get()) {return;}
        if (!inMainHand || !(shooter instanceof Player player)) {return;}

        PlayerGunHeat.pullFromGun(player, data);
    }

}
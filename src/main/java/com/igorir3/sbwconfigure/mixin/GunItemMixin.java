package com.igorir3.sbwconfigure.mixin;

import com.igorir3.sbwconfigure.config;
import com.igorir3.sbwconfigure.PlayerGunHeat;

import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.item.gun.GunItem;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GunItem.class, remap = false)
public abstract class GunItemMixin {

    @Inject(method = "shoot(Lcom/atsuishio/superbwarfare/data/gun/ShootParameters;)V", at = @At("HEAD"))
    private void sbwconfigure$pushGlobalHeatBeforeShoot(
            @NotNull ShootParameters parameters,
            CallbackInfo ci)
    {
        if (!config.ENABLE_GLOBAL_PLAYER_HEAT.get()) {return;}
        Player player = sbwconfigure$getPlayer(parameters);

        if (player == null) {return;}
        PlayerGunHeat.pushToGun(player, parameters.data());
    }

    @Inject(method = "shoot(Lcom/atsuishio/superbwarfare/data/gun/ShootParameters;)V", at = @At("RETURN"))
    private void sbwconfigure$pullGlobalHeatAfterShoot(
            @NotNull ShootParameters parameters,
            CallbackInfo ci)
    {
        if (!config.ENABLE_GLOBAL_PLAYER_HEAT.get()) {return;}

        Player player = sbwconfigure$getPlayer(parameters);

        if (player == null) {return;}

        PlayerGunHeat.pullFromGun(player, parameters.data());
    }

    @Nullable
    private Player sbwconfigure$getPlayer(ShootParameters parameters) {
        Entity shooter = parameters.shooter();

        if (shooter instanceof Player player) {return player;}

        Entity ammoSupplier = parameters.ammoSupplier();

        if (ammoSupplier instanceof Player player) {return player;}

        return null;
    }
}
package com.igorir3.sbwconfigure.mixin;

import com.atsuishio.superbwarfare.client.overlay.HeatBarOverlay;
import com.igorir3.sbwconfigure.client.ClientGunHeat;
import com.igorir3.sbwconfigure.config;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = HeatBarOverlay.class, remap = false)
public class HeatBarOverlayMixin {
    @ModifyVariable(method = "render", at = @At("STORE"), ordinal = 0)
    private double sbwconfigure$useGlobalHeat(double original) {
        if (!config.ENABLE_GLOBAL_PLAYER_HEAT.get()) {return original;}

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null) {return original;}

        return ClientGunHeat.getHeat(player);
    }


}

package com.igorir3.sbwconfigure.event;

import com.igorir3.sbwconfigure.PlayerGunHeat;
import com.igorir3.sbwconfigure.config;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class PlayerHeatEvent {
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {return;}
        if (!config.ENABLE_GLOBAL_PLAYER_HEAT.get()) {return;}

        PlayerGunHeat.backgroundCooldown(player);
    }
}

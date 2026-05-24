package com.igorir3.sbwconfigure.client;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ClientGunHeat {
    private static double heat = 0;
    private static boolean overHeat = false;

    private static double naturalCooldown = 0.25;
    private static double snowRate = 1.0;
    private static double waterRate = 1.0;
    private static double fireRate = 1.0;
    private static double lavaRate = 1.0;

    private static long lastUpdateTime = System.currentTimeMillis();

    private static int lastSelectedSlot = -1;
    private static boolean wasHoldingGun = false;

    private ClientGunHeat() {}

    public static double getHeat(Player player)
    {
        ItemStack stack = player.getMainHandItem();

        if (stack.getItem() instanceof GunItem)
        {
            GunData data = GunData.from(stack);
            var computed = data.compute();

            int selectedSlot = player.getInventory().selected;
            boolean justEquippedGun = !wasHoldingGun || selectedSlot != lastSelectedSlot;

            if (justEquippedGun)
            {
                data.heat.set(heat);
                data.overHeat.set(overHeat);
            }
            else {
                heat = data.heat.get();
                overHeat = data.overHeat.get();
            }

            naturalCooldown = computed.naturalCooldown;
            snowRate = computed.inSnowCooldownRate;
            waterRate = computed.inWaterCooldownRate;
            fireRate = computed.inFireCooldownRate;
            lavaRate = computed.inLavaCooldownRate;

            lastSelectedSlot = selectedSlot;
            wasHoldingGun = true;
            lastUpdateTime = System.currentTimeMillis();

            return heat;
        }

        wasHoldingGun = false;
        lastSelectedSlot = -1;

        updateBackgroundCooldown(player);
        return heat;
    }

    private static void updateBackgroundCooldown(Player player)
    {
        long now = System.currentTimeMillis();
        long deltaMs = now - lastUpdateTime;

        if (deltaMs <= 0) {return;}

        double ticks = deltaMs / 50.0;
        double rate = getEnvironmentRate(player);

        heat = Math.max(heat - naturalCooldown * rate * ticks, 0);

        if (heat < 80) {overHeat = false;}

        lastUpdateTime = now;
    }

    private static double getEnvironmentRate(Player player) {
        if (player.wasInPowderSnow) {return snowRate;}
        if (player.isInWaterOrRain()) {return waterRate;}
        if (player.isOnFire()) {return fireRate;}
        if (player.isInLava()) {return lavaRate;}

        return 1.0;
    }

    public static boolean isOverHeat() {
        return overHeat;
    }

    public static void reset() {
        heat = 0;
        overHeat = false;
        lastUpdateTime = System.currentTimeMillis();
    }
}
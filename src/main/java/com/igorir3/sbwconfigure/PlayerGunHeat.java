package com.igorir3.sbwconfigure;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.item.gun.GunItem;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public final class PlayerGunHeat
{
    // TODO: Заменить NeoForge Attachment если будет не в падлу
    // а мне в падлу....

    private static final String ROOT = "sbwconfigure";
    private static final String HEAT = "GlobalGunHeat";
    private static final String OVER_HEAT = "GlobalGunOverHeat";
    private static final String NATURAL_COOLDOWN = "NaturalCooldown";
    private static final String SNOW_RATE = "SnowCooldownRate";
    private static final String WATER_RATE = "WaterCooldownRate";
    private static final String FIRE_RATE = "FireCooldownRate";
    private static final String LAVA_RATE = "LavaCooldownRate";
    private static final String LAST_GUN_ID = "LastGunId";

    private PlayerGunHeat() {
    }

    public static double getHeat(Player player) {
        return getRoot(player).getDouble(HEAT);
    }

    public static void setHeat(Player player, double value)
    {
        CompoundTag root = getRoot(player);
        root.putDouble(HEAT, Math.max(value, 0.0));
        saveRoot(player, root);
    }

    public static boolean isOverHeat(Player player) {
        return getRoot(player).getBoolean(OVER_HEAT);
    }

    public static void setOverHeat(Player player, boolean value)
    {
        CompoundTag root = getRoot(player);
        root.putBoolean(OVER_HEAT, value);
        saveRoot(player, root);
    }

    public static void pushToGun(Player player, com.atsuishio.superbwarfare.data.gun.GunData data)
    {
        data.heat.set(getHeat(player));
        data.overHeat.set(isOverHeat(player));
    }

    public static void pullFromGun(Player player, com.atsuishio.superbwarfare.data.gun.GunData data)
    {
        setHeat(player, data.heat.get());
        setOverHeat(player, data.overHeat.get());
    }

    private static CompoundTag getRoot(Player player)
    {
        CompoundTag persistentData = player.getPersistentData();

        if (!persistentData.contains(ROOT))
        {
            persistentData.put(ROOT, new CompoundTag());
        }

        return persistentData.getCompound(ROOT);
    }

    public static void saveCoolingProfile(Player player, GunData data) {
        var computed = data.compute();

        CompoundTag root = getRoot(player);

        root.putDouble(NATURAL_COOLDOWN, computed.naturalCooldown);
        root.putDouble(SNOW_RATE, computed.inSnowCooldownRate);
        root.putDouble(WATER_RATE, computed.inWaterCooldownRate);
        root.putDouble(FIRE_RATE, computed.inFireCooldownRate);
        root.putDouble(LAVA_RATE, computed.inLavaCooldownRate);
        root.putString(LAST_GUN_ID, data.id);

        saveRoot(player, root);
    }

    public static void backgroundCooldown(Player player) {
        if (isHoldingGun(player)) {return;}

        double heat = getHeat(player);

        if (heat <= 0) {return;}

        CompoundTag root = getRoot(player);

        double naturalCooldown = root.contains(NATURAL_COOLDOWN) ? root.getDouble(NATURAL_COOLDOWN) : 0.25;
        double rate = getEnvironmentRate(player, root);

        setHeat(player, Math.max(heat - naturalCooldown * rate, 0));

        if (getHeat(player) < 80 && isOverHeat(player)) {
            setOverHeat(player, false);
        }
    }

    private static double getEnvironmentRate(Player player, CompoundTag root) {
        if (player.wasInPowderSnow) {return root.contains(SNOW_RATE) ? root.getDouble(SNOW_RATE) : 1.5;}
        if (player.isInWaterOrRain()) {return root.contains(WATER_RATE) ? root.getDouble(WATER_RATE) : 1.1;}
        if (player.isOnFire()) {return root.contains(FIRE_RATE) ? root.getDouble(FIRE_RATE) : 0.6;}
        if (player.isInLava()) {return root.contains(LAVA_RATE) ? root.getDouble(LAVA_RATE) : 0.2;}

        return 1.0;
    }

    private static boolean isHoldingGun(Player player) {
        ItemStack stack = player.getMainHandItem();
        return stack.getItem() instanceof GunItem;
    }


    private static void saveRoot(Player player, CompoundTag root) {
        player.getPersistentData().put(ROOT, root);
    }
}
package com.igorir3.sbwconfigure;


import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class config
{
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLE_GLOBAL_PLAYER_HEAT;
    public static final ModConfigSpec.BooleanValue IGNORE_GUN_PERKS;
    public static final ModConfigSpec.BooleanValue IGNORE_HEADSHOTS;
    public static final ModConfigSpec.BooleanValue DISABLE_AUTO_LANDING_SEARCH;
    public static final ModConfigSpec.BooleanValue ENABLE_VEHICLE_DAMAGE_MODIFIERS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> VEHICLE_DAMAGE_MODIFIER_RULES;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("gun");

        ENABLE_GLOBAL_PLAYER_HEAT = builder
                .comment("If enabled, the weapon's heat will be tied to the player")
                .define("enableGlobalPlayerHeat", false);

        IGNORE_GUN_PERKS = builder
                .comment("""
                        Disables perks as mechanics. Weapons can still have perks (They will not be deleted),
                        but even the display will be disabled""")
                .define("ignoreGunPerks", false);

        IGNORE_HEADSHOTS = builder
                .comment("If enabled, Headshots will be ignored")
                .define("ignoreHeadshots", false);
        builder.pop();

        builder.push("vehicle");

        DISABLE_AUTO_LANDING_SEARCH = builder
                .comment("""
                        In short, SBW has a function for finding an auto-landing point. The problem is that this function
                        makes the helicopter check for this block every tick within a radius of 30 blocks
                        (РАДИУС 30 блоков! КАЖДЫЙ ТИК БЛ###). I had a TPS of 11 on the LDS with 3 helicopters,
                        so think about it.
                        When enabled, this parameter simply blocks this feature.
                        As a result, auto-landing becomes unavailable""")
                .define("disableAutoLandingSearch", true);

        ENABLE_VEHICLE_DAMAGE_MODIFIERS = builder
                .comment("Enabling global editing of damage parameters for vehicle")
                .define("enableGlobalVehicleDamageModifiers", false);

        VEHICLE_DAMAGE_MODIFIER_RULES = builder
                .comment("""
                Format:
                Mode|Parameter
                
                Modes:
                    add - Adding a rule
                    replace - Replacing a rule based on the source. It is worth noting that if the rule
                        does not exist, it will simply be added. Therefore, if you are unsure, use `replace`
                    replace_exact - It is similar to replace, but it also checks the operation.
                        So, if there are two operations:
                            `minecraft:arrow - 5`
                            `minecraft:arrow * 5`
                        and you write `replace_exact|minecraft:arrow * 1`,
                        it will only replace `minecraft:arrow * 5`, but `minecraft:arrow - 5` will be ignored.
    
                        There are several operations:
                            MULTIPLY - *
                            REDUCE - `-`, if you want to increase, use negative numbers.
                            IMMUNITY - without char
                
                    remove - Deleting a rule based on the source
                    remove_exact - Similarly to remove, and logically similar to replace_exact,
                        it also removes rules based on full source/operation similarity
                
                Parameters:
                    Parameters are entered in the following format: [source] [*- ] [value]
                    There is also a special entry called `All`, which applies to all types

                        example from annihilator.json:
                            "All * 0.1",
                            "minecraft:arrow 0",
                            "minecraft:trident 0",
                            "minecraft:mob_attack 0",
                            "minecraft:mob_attack_no_aggro 0",
                            "minecraft:mob_projectile 0",
                            "minecraft:player_attack 0",
                            "#superbwarfare:projectile 0",
                            "#superbwarfare:grapeshot_hit 0",
                            "superbwarfare:vehicle_strike 0",
                            "minecraft:explosion * 0.7",
                            "superbwarfare:custom_explosion * 0.2",
                            "superbwarfare:projectile_explosion * 0.2",
                            "superbwarfare:mine * 0.2",
                            "superbwarfare:lunge_mine * 0.24",
                            "superbwarfare:projectile_hit * 0.3",
                            "@#superbwarfare:aerial_bomb * 8",
                            "#superbwarfare:projectile_absolute * 0.04",
                            "@superbwarfare:c4 * 10",
                            "@superbwarfare:gun_grenade * 3",
                            "@superbwarfare:cannon_shell * 3",
                            "All - 12"
                """)
                .defineListAllowEmpty(
                        "rules",
                        List.of(
                                "remove|All",
                                "remove_exact|minecraft:player_attack 0",
                                "remove_exact|#superbwarfare:projectile 0",
                                "replace|minecraft:arrow * 1000"),
                        () -> "",
                        value -> value instanceof String);

        builder.pop();

        SPEC = builder.build();
    }
}
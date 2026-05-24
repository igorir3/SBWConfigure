package com.igorir3.sbwconfigure;

import com.igorir3.sbwconfigure.config;
import com.igorir3.sbwconfigure.event.PlayerHeatEvent;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(sbwconfigure.MODID)
public class sbwconfigure {
    public static final String MODID = "sbwconfigure";
    public sbwconfigure(ModContainer container)
    {
        container.registerConfig(ModConfig.Type.COMMON, config.SPEC);
        NeoForge.EVENT_BUS.register(PlayerHeatEvent.class);
    }

}
package com.itmecasey.smootherfont.neoforge;

import com.itmecasey.smootherfont.SmootherFontRuntime;
import com.itmecasey.smootherfont.core.SmootherFontConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

/**
 * NeoForge entrypoint for SmootherFont (1.21.1 and 26.1.2-26.3).
 */
@Mod(SmootherFontRuntime.MOD_ID)
public class SmootherFontNeoForge {
    public SmootherFontNeoForge(IEventBus modBus, ModContainer container) {
        Path configDir = FMLPaths.CONFIGDIR.get();
        NeoForgeConfig.prepareMigration(configDir);
        SmootherFontRuntime.init(configDir, NeoForgeConfig::saveFrom);
        container.registerConfig(ModConfig.Type.CLIENT, NeoForgeConfig.SPEC, SmootherFontConfig.TOML_RELATIVE_PATH);
        modBus.addListener((ModConfigEvent.Loading e) -> NeoForgeConfig.onConfigLoadOrReload(e.getConfig()));
        modBus.addListener((ModConfigEvent.Reloading e) -> NeoForgeConfig.onConfigLoadOrReload(e.getConfig()));
        NeoForgeConfigScreen.register(container);
    }
}

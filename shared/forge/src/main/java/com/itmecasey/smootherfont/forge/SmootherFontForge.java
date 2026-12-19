package com.itmecasey.smootherfont.forge;

import com.itmecasey.smootherfont.SmootherFontRuntime;
import com.itmecasey.smootherfont.core.SmootherFontConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;

/**
 * Forge entrypoint for SmootherFont (1.21.1 and 26.1.2-26.3).
 */
@Mod(SmootherFontRuntime.MOD_ID)
public class SmootherFontForge {
    public SmootherFontForge(FMLJavaModLoadingContext context) {
        Path configDir = FMLPaths.CONFIGDIR.get();
        ForgeConfig.prepareMigration(configDir);
        SmootherFontRuntime.init(configDir, ForgeConfig::saveFrom);
        context.registerConfig(ModConfig.Type.CLIENT, ForgeConfig.SPEC, SmootherFontConfig.TOML_RELATIVE_PATH);
        ForgeConfigHelper.register(context);
    }
}

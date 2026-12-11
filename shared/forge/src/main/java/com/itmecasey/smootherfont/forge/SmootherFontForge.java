package com.itmecasey.smootherfont.forge;

import com.itmecasey.smootherfont.SmootherFontRuntime;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Forge entrypoint for SmootherFont (1.21.1 and 26.1.2â€“26.3).
 */
@Mod(SmootherFontRuntime.MOD_ID)
public class SmootherFontForge {
    public SmootherFontForge() {
        SmootherFontRuntime.init(FMLPaths.CONFIGDIR.get());
    }
}

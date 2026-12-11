package com.itmecasey.smootherfont.neoforge;

import com.itmecasey.smootherfont.SmootherFontRuntime;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

/**
 * NeoForge entrypoint for SmootherFont (1.21.1 and 26.1.2â€“26.3).
 */
@Mod(SmootherFontRuntime.MOD_ID)
public class SmootherFontNeoForge {
    public SmootherFontNeoForge() {
        SmootherFontRuntime.init(FMLPaths.CONFIGDIR.get());
    }
}

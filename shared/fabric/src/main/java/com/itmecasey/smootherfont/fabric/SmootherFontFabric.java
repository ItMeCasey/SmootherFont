package com.itmecasey.smootherfont.fabric;

import com.itmecasey.smootherfont.SmootherFontRuntime;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Fabric client entrypoint for SmootherFont (1.21.1 and 26.1.2â€“26.3).
 */
public class SmootherFontFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SmootherFontRuntime.init(FabricLoader.getInstance().getConfigDir());
    }
}

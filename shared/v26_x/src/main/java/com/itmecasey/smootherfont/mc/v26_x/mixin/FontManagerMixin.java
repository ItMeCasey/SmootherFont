package com.itmecasey.smootherfont.mc.v26_x.mixin;

import com.mojang.blaze3d.font.GlyphProvider;
import com.itmecasey.smootherfont.SmootherFontRuntime;
import com.itmecasey.smootherfont.core.SmootherFontConfig;
import com.itmecasey.smootherfont.mc.v26_x.SmootherGlyphProvider;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.FontOption;
import net.minecraft.resources.Identifier;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(FontManager.class)
public class FontManagerMixin {
    private static final Identifier DEFAULT_FONT = Identifier.withDefaultNamespace("default");
    private static final Identifier UNIFORM_FONT = Identifier.withDefaultNamespace("uniform");
    private static final Identifier ALT_FONT = Identifier.withDefaultNamespace("alt");
    private static Method fontSetsMethod;

    @SuppressWarnings("unchecked")
    @Inject(method = "apply", at = @At("HEAD"))
    private void smootherfont$injectProviders(@Coerce Object preparation, ProfilerFiller profiler, CallbackInfo ci) {
        if (!SmootherFontRuntime.isInitialized()) {
            return;
        }
        SmootherFontRuntime runtime = SmootherFontRuntime.get();
        SmootherFontConfig cfg = runtime.getConfig();
        if (runtime.getRegularFace() == null) {
            return;
        }

        try {
            if (fontSetsMethod == null) {
                fontSetsMethod = preparation.getClass().getDeclaredMethod("fontSets");
                fontSetsMethod.setAccessible(true);
            }
            Map<Identifier, List<GlyphProvider.Conditional>> preparedSets =
                    (Map<Identifier, List<GlyphProvider.Conditional>>) fontSetsMethod.invoke(preparation);

            for (Map.Entry<Identifier, List<GlyphProvider.Conditional>> entry : preparedSets.entrySet()) {
                Identifier id = entry.getKey();
                boolean shouldReplace = (id.equals(DEFAULT_FONT) && cfg.replaceDefault)
                        || (id.equals(UNIFORM_FONT) && cfg.replaceUniform)
                        || (id.equals(ALT_FONT) && cfg.replaceAlt);
                if (!shouldReplace) {
                    continue;
                }

                List<GlyphProvider.Conditional> existing = entry.getValue();
                List<GlyphProvider.Conditional> updated = new ArrayList<>(existing.size() + 1);
                updated.addAll(existing);
                updated.add(new GlyphProvider.Conditional(new SmootherGlyphProvider(runtime), FontOption.Filter.ALWAYS_PASS));
                entry.setValue(updated);
            }
        } catch (Exception e) {
            SmootherFontRuntime.LOGGER.error("Failed to inject SmootherFont provider into FontManager", e);
        }
    }
}

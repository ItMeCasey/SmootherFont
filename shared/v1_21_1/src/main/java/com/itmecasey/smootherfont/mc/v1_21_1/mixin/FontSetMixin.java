package com.itmecasey.smootherfont.mc.v1_21_1.mixin;

import com.mojang.blaze3d.font.GlyphProvider;
import com.itmecasey.smootherfont.SmootherFontRuntime;
import com.itmecasey.smootherfont.core.SmootherFontConfig;
import com.itmecasey.smootherfont.mc.v1_21_1.SmootherGlyphProvider;
import net.minecraft.client.gui.font.FontOption;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

@Mixin(FontSet.class)
public abstract class FontSetMixin {
    private static final ResourceLocation DEFAULT_FONT = ResourceLocation.withDefaultNamespace("default");
    private static final ResourceLocation UNIFORM_FONT = ResourceLocation.withDefaultNamespace("uniform");
    private static final ResourceLocation ALT_FONT = ResourceLocation.withDefaultNamespace("alt");

    @Shadow
    public abstract ResourceLocation name();

    @ModifyVariable(method = "reload(Ljava/util/List;Ljava/util/Set;)V", at = @At("HEAD"), argsOnly = true)
    private List<GlyphProvider.Conditional> smootherfont$prependProvider(List<GlyphProvider.Conditional> providers) {
        if (!SmootherFontRuntime.isInitialized()) {
            return providers;
        }
        SmootherFontRuntime runtime = SmootherFontRuntime.get();
        SmootherFontConfig cfg = runtime.getConfig();
        if (runtime.getRegularFace() == null) {
            return providers;
        }

        ResourceLocation id = this.name();
        boolean shouldReplace = (id.equals(DEFAULT_FONT) && cfg.replaceDefault)
                || (id.equals(UNIFORM_FONT) && cfg.replaceUniform)
                || (id.equals(ALT_FONT) && cfg.replaceAlt);
        if (!shouldReplace) {
            return providers;
        }

        List<GlyphProvider.Conditional> updated = new ArrayList<>(providers.size() + 1);
        updated.add(new GlyphProvider.Conditional(new SmootherGlyphProvider(runtime), FontOption.Filter.ALWAYS_PASS));
        updated.addAll(providers);
        return updated;
    }
}

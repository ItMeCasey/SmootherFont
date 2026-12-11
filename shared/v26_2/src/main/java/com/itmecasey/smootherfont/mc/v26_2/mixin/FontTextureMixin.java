package com.itmecasey.smootherfont.mc.v26_2.mixin;

import com.itmecasey.smootherfont.SmootherFontRuntime;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.gui.font.FontTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FontTexture.class)
public abstract class FontTextureMixin extends AbstractTexture {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void smootherfont$enableLinearFilter(CallbackInfo ci) {
        if (SmootherFontRuntime.isInitialized()) {
            this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        }
    }
}

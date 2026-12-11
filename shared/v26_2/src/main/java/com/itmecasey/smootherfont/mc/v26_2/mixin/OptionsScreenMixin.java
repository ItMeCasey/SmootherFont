package com.itmecasey.smootherfont.mc.v26_2.mixin;

import com.itmecasey.smootherfont.mc.v26_2.SmootherFontScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
    protected OptionsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void smootherfont$addConfigButton(CallbackInfo ci) {
        this.addRenderableWidget(Button.builder(
                Component.literal("SmootherFont"),
                btn -> Minecraft.getInstance().setScreenAndShow(new SmootherFontScreen(this))
        ).bounds(this.width - 96, 6, 90, 20).build());
    }
}

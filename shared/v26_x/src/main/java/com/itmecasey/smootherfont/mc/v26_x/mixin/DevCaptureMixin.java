package com.itmecasey.smootherfont.mc.v26_x.mixin;

import com.itmecasey.smootherfont.SmootherFontRuntime;
import com.itmecasey.smootherfont.mc.v26_x.SmootherFontScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Dev-only background screenshot tour activated only when -Dsmootherfont.captureDir is set.
 * Uses Minecraft's internal Screenshot.takeScreenshot without touching OS focus, mouse, or keyboard.
 */
@Mixin(Minecraft.class)
public class DevCaptureMixin {
    private static int step = 0;
    private static int waitTicks = 0;

    @Inject(method = "tick", at = @At("TAIL"))
    private void smootherfont$devCaptureTick(CallbackInfo ci) {
        String dirProp = System.getProperty("smootherfont.captureDir");
        if (dirProp == null || dirProp.isBlank()) {
            return;
        }
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        Minecraft mc = (Minecraft) (Object) this;
        Path outDir = Path.of(dirProp);

        if (step == 0 && mc.screen instanceof TitleScreen ts) {
            for (GuiEventListener child : ts.children()) {
                if (child instanceof Button btn && btn.getMessage().getString().contains("Test World")) {
                    btn.onPress(null);
                    step = 1;
                    waitTicks = 15;
                    return;
                }
            }
        } else if (step == 1 && mc.screen instanceof CreateWorldScreen cws) {
            for (GuiEventListener child : cws.children()) {
                if (child instanceof Button btn && btn.getMessage().getString().contains("Create")) {
                    btn.onPress(null);
                    step = 2;
                    waitTicks = 100;
                    return;
                }
            }
        } else if (step == 2 && mc.player != null && mc.level != null) {
            mc.setScreen(null);
            mc.options.hideGui = true;
            mc.player.connection.sendCommand("time set noon");
            mc.player.connection.sendCommand("weather clear");
            mc.player.connection.sendCommand("fill -3 119 -2 3 119 5 minecraft:grass_block");
            mc.player.connection.sendCommand("fill -3 120 -2 3 125 5 minecraft:air");
            mc.player.connection.sendCommand("tp @s 0.5 120 0.5 0 8");
            mc.player.connection.sendCommand("setblock 0 120 2 minecraft:oak_sign[rotation=8]{front_text:{messages:[\"SmootherFont\",\"Crisp Vector Text\",\"1.21.1 - 26.3\",\"Any Scale!\"]}}");
            step = 3;
            waitTicks = 30;
        } else if (step == 3 && mc.player != null) {
            lockCamera(mc);
            grab(mc, outDir.resolve("hq_sign_smoother.png"));
            step = 4;
            waitTicks = 5;
        } else if (step == 4 && mc.player != null) {
            mc.options.hideGui = false;
            mc.setScreen(new PauseScreen(true));
            step = 5;
            waitTicks = 10;
        } else if (step == 5) {
            grab(mc, outDir.resolve("hq_menu_smoother.png"));
            mc.setScreen(new SmootherFontScreen(null));
            step = 6;
            waitTicks = 10;
        } else if (step == 6) {
            grab(mc, outDir.resolve("hq_settings_smoother.png"));
            SmootherFontRuntime.get().getConfig().replaceDefault = false;
            SmootherFontRuntime.get().saveAndReload();
            mc.reloadResourcePacks();
            step = 7;
            waitTicks = 70;
        } else if (step == 7 && mc.player != null) {
            mc.setScreen(new PauseScreen(true));
            step = 8;
            waitTicks = 10;
        } else if (step == 8) {
            grab(mc, outDir.resolve("hq_menu_vanilla.png"));
            mc.options.hideGui = true;
            mc.setScreen(null);
            lockCamera(mc);
            step = 9;
            waitTicks = 10;
        } else if (step == 9 && mc.player != null) {
            lockCamera(mc);
            grab(mc, outDir.resolve("hq_sign_vanilla.png"));
            step = 10;
            waitTicks = 10;
        } else if (step == 10) {
            SmootherFontRuntime.get().getConfig().replaceDefault = true;
            SmootherFontRuntime.get().saveAndReload();
            mc.stop();
            step = 11;
        }
    }

    private static void lockCamera(Minecraft mc) {
        if (mc.player != null) {
            mc.player.setPos(0.5, 120.0, 0.5);
            mc.player.setYRot(0.0f);
            mc.player.setXRot(8.0f);
        }
    }

    private static void grab(Minecraft mc, Path dest) {
        try {
            Files.createDirectories(dest.getParent());
            Screenshot.takeScreenshot(mc.getMainRenderTarget(), image -> {
                try (image) {
                    image.writeToFile(dest);
                } catch (Exception e) {
                    SmootherFontRuntime.LOGGER.error("Failed to save screenshot {}", dest, e);
                }
            });
        } catch (Exception e) {
            SmootherFontRuntime.LOGGER.error("Failed to capture screenshot {}", dest, e);
        }
    }
}

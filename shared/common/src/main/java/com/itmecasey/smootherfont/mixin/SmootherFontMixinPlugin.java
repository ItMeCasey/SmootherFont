package com.itmecasey.smootherfont.mixin;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Version-gating Mixin plugin for SmootherFont's combined loader JARs.
 * Reads Minecraft's {@code version.json} resource (without loading any Minecraft classes)
 * and dynamically supplies only the Mixins matching the active Minecraft version via {@link #getMixins()}.
 */
public class SmootherFontMixinPlugin implements IMixinConfigPlugin {
    private static final String MC_VERSION = detectMinecraftVersion();
    private String mixinPackage = "";

    private static String detectMinecraftVersion() {
        ClassLoader cl = SmootherFontMixinPlugin.class.getClassLoader();
        try (InputStream in = cl.getResourceAsStream("version.json")) {
            if (in != null) {
                JsonObject obj = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                if (obj.has("id")) {
                    return obj.get("id").getAsString();
                }
            }
        } catch (Exception ignored) {
        }
        if (cl.getResource("com/mojang/blaze3d/font/SheetGlyphInfo.class") != null
                || cl.getResource("net/minecraft/class_383.class") != null) {
            return "1.21.1";
        }
        if (cl.getResource("com/mojang/renderpearl/api/textures/GpuTexture.class") != null) {
            return "26.3";
        }
        return "26.1.2";
    }

    @Override
    public void onLoad(String mixinPackage) {
        this.mixinPackage = mixinPackage != null ? mixinPackage : "";
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        if (mixinPackage.contains(".v1_21_1.") && MC_VERSION.startsWith("1.21")) {
            return List.of("FontSetMixin", "OptionsScreenMixin");
        }
        if (mixinPackage.contains(".v26_3.") && MC_VERSION.startsWith("26.3")) {
            return List.of("FontManagerMixin", "OptionsScreenMixin");
        }
        if (mixinPackage.contains(".v26_2.") && MC_VERSION.startsWith("26.2")) {
            return List.of("FontManagerMixin", "FontTextureMixin", "OptionsScreenMixin");
        }
        if (mixinPackage.contains(".v26_x.") && MC_VERSION.startsWith("26.1")) {
            if (System.getProperty("smootherfont.captureDir") != null) {
                return List.of("FontManagerMixin", "FontTextureMixin", "OptionsScreenMixin", "DevCaptureMixin");
            }
            return List.of("FontManagerMixin", "FontTextureMixin", "OptionsScreenMixin");
        }
        return Collections.emptyList();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}

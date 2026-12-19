package com.itmecasey.smootherfont.mc.v1_21_1;

import com.itmecasey.smootherfont.SmootherFontRuntime;
import com.itmecasey.smootherfont.core.FontFamily;
import com.itmecasey.smootherfont.core.SmootherFontConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * In-game configuration screen for SmootherFont (Minecraft 1.21.1).
 */
public class SmootherFontScreen extends Screen {
    private static final int FONTS_PER_PAGE = 5;

    private final Screen parent;
    private final SmootherFontConfig config;
    private final List<FontFamily> fonts;
    private int page = 0;

    public SmootherFontScreen(Screen parent) {
        super(Component.literal("SmootherFont Settings"));
        this.parent = parent;
        SmootherFontRuntime runtime = SmootherFontRuntime.get();
        runtime.getRegistry().scanCustomFonts(runtime.getConfigDir());
        this.config = runtime.getConfig();
        this.fonts = runtime.getRegistry().getAllFonts();
    }

    @Override
    protected void init() {
        clearWidgets();
        int leftX = this.width / 2 - 195;
        int rightX = this.width / 2 + 10;
        int listTop = 44;

        int totalPages = Math.max(1, (int) Math.ceil(fonts.size() / (double) FONTS_PER_PAGE));
        page = Math.max(0, Math.min(page, totalPages - 1));

        int start = page * FONTS_PER_PAGE;
        int end = Math.min(fonts.size(), start + FONTS_PER_PAGE);

        for (int i = start; i < end; i++) {
            FontFamily family = fonts.get(i);
            int row = i - start;
            boolean selected = family.getId().equals(config.activeFontId);
            String label = (selected ? "> " : "") + family.getDisplayName() + " [" + family.getCategory().getLabel() + "]";

            addRenderableWidget(Button.builder(
                    Component.literal(label).withStyle(selected ? ChatFormatting.GREEN : ChatFormatting.WHITE),
                    btn -> {
                        config.activeFontId = family.getId();
                        applyAndRefresh();
                        rebuildWidgets();
                    }
            ).bounds(leftX, listTop + row * 22, 185, 19).build());
        }

        if (totalPages > 1) {
            addRenderableWidget(Button.builder(Component.literal("< Prev"), btn -> {
                if (page > 0) {
                    page--;
                    rebuildWidgets();
                }
            }).bounds(leftX, listTop + FONTS_PER_PAGE * 22 + 2, 88, 19).build());

            addRenderableWidget(Button.builder(Component.literal("Next >"), btn -> {
                if (page < totalPages - 1) {
                    page++;
                    rebuildWidgets();
                }
            }).bounds(leftX + 97, listTop + FONTS_PER_PAGE * 22 + 2, 88, 19).build());
        }

        // Right column: Sliders & toggles
        addRenderableWidget(new ScaleSlider(rightX, listTop, 185, 19));
        addRenderableWidget(new OffsetSlider(rightX, listTop + 22, 185, 19));
        addRenderableWidget(new OversampleSlider(rightX, listTop + 44, 185, 19));

        addRenderableWidget(Button.builder(
                Component.literal("Replace Default: " + (config.replaceDefault ? "ON" : "OFF")),
                btn -> {
                    config.replaceDefault = !config.replaceDefault;
                    btn.setMessage(Component.literal("Replace Default: " + (config.replaceDefault ? "ON" : "OFF")));
                }
        ).bounds(rightX, listTop + 68, 185, 19).build());

        addRenderableWidget(Button.builder(
                Component.literal("Replace Uniform: " + (config.replaceUniform ? "ON" : "OFF")),
                btn -> {
                    config.replaceUniform = !config.replaceUniform;
                    btn.setMessage(Component.literal("Replace Uniform: " + (config.replaceUniform ? "ON" : "OFF")));
                }
        ).bounds(rightX, listTop + 90, 185, 19).build());

        addRenderableWidget(Button.builder(
                Component.literal("Replace Enchanting Alt: " + (config.replaceAlt ? "ON" : "OFF")),
                btn -> {
                    config.replaceAlt = !config.replaceAlt;
                    btn.setMessage(Component.literal("Replace Enchanting Alt: " + (config.replaceAlt ? "ON" : "OFF")));
                }
        ).bounds(rightX, listTop + 112, 185, 19).build());

        // Bottom buttons
        addRenderableWidget(Button.builder(Component.literal("Apply & Save"), btn -> applyAndRefresh())
                .bounds(this.width / 2 - 155, this.height - 26, 150, 19).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), btn -> {
            applyAndRefresh();
            Minecraft.getInstance().setScreen(parent);
        }).bounds(this.width / 2 + 5, this.height - 26, 150, 19).build());
    }

    private void applyAndRefresh() {
        SmootherFontRuntime.get().saveAndReload();
        Minecraft.getInstance().reloadResourcePacks();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);

        FontFamily active = SmootherFontRuntime.get().getRegistry().getActiveFont(config);
        graphics.drawCenteredString(
                this.font,
                Component.literal("Active: " + active.getDisplayName() + " (" + active.getCategory().getLabel() + ")").withStyle(ChatFormatting.AQUA),
                this.width / 2,
                26,
                0xFF55FFFF
        );

        int previewY = this.height - 50;
        graphics.fill(this.width / 2 - 195, previewY - 6, this.width / 2 + 195, previewY + 18, 0x66000000);
        Component preview = Component.literal("Preview: ")
                .append(Component.literal("Bold Text").withStyle(ChatFormatting.BOLD))
                .append(Component.literal(" | The quick brown fox 0123456789"));
        graphics.drawCenteredString(
                this.font,
                preview,
                this.width / 2,
                previewY + 2,
                0xFFFFFFFF
        );
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    private class ScaleSlider extends AbstractSliderButton {
        ScaleSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(), (config.fontScale - 0.75f) / 0.75f);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(String.format("Font Scale: %.2fx", config.fontScale)));
        }

        @Override
        protected void applyValue() {
            config.fontScale = 0.75f + (float) this.value * 0.75f;
        }
    }

    private class OffsetSlider extends AbstractSliderButton {
        OffsetSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(), (config.verticalOffset + 2.0f) / 4.0f);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(String.format("Vertical Offset: %.1f px", config.verticalOffset)));
        }

        @Override
        protected void applyValue() {
            config.verticalOffset = -2.0f + (float) this.value * 4.0f;
        }
    }

    private class OversampleSlider extends AbstractSliderButton {
        OversampleSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(), (config.oversample - 2.0f) / 6.0f);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(String.format("Smoothness (Oversample): %.0fx", config.oversample)));
        }

        @Override
        protected void applyValue() {
            config.oversample = Math.round(2.0f + (float) this.value * 6.0f);
        }
    }
}

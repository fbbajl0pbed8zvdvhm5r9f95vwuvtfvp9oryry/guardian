package net.minecraft.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

@Environment(EnvType.CLIENT)
public class FocusableTextWidget extends MultiLineTextWidget {
    public static final int DEFAULT_PADDING = 4;
    private final boolean alwaysShowBorder;
    private final boolean fillBackground;
    private final int padding;

    public FocusableTextWidget(int maxWidth, Component message, Font font) {
        this(maxWidth, message, font, 4);
    }

    public FocusableTextWidget(int maxWidth, Component message, Font font, int padding) {
        this(maxWidth, message, font, true, true, padding);
    }

    public FocusableTextWidget(int i, Component component, Font font, boolean bl, boolean bl2, int j) {
        super(component, font);
        this.setMaxWidth(i);
        this.setCentered(true);
        this.active = true;
        this.alwaysShowBorder = bl;
        this.fillBackground = bl2;
        this.padding = j;
    }

    public void containWithin(int width) {
        this.setMaxWidth(width - this.padding * 4);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        narrationElementOutput.add(NarratedElementType.TITLE, this.getMessage());
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int i = this.getX() - this.padding;
        int j = this.getY() - this.padding;
        int k = this.getWidth() + this.padding * 2;
        int l = this.getHeight() + this.padding * 2;
        int m = ARGB.color(this.alpha, this.alwaysShowBorder ? (this.isFocused() ? -1 : -6250336) : -1);
        if (this.fillBackground) {
            guiGraphics.fill(i + 1, j, i + k, j + l, ARGB.color(this.alpha, -16777216));
        }

        if (this.isFocused() || this.alwaysShowBorder) {
            guiGraphics.renderOutline(i, j, k, l, m);
        }

        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void playDownSound(SoundManager handler) {
    }
}


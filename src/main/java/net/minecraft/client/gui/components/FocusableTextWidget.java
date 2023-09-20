package net.minecraft.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class FocusableTextWidget extends MultiLineTextWidget {
    private static final int BACKGROUND_COLOR = 1426063360;
    private static final int PADDING = 4;
    private final boolean alwaysShowBorder;

    public FocusableTextWidget(int maxWidth, Component message, Font font) {
        this(maxWidth, message, font, true);
    }

    public FocusableTextWidget(int maxWidth, Component message, Font font, boolean alwaysShowBorder) {
        super(message, font);
        this.setMaxWidth(maxWidth);
        this.setCentered(true);
        this.active = true;
        this.alwaysShowBorder = alwaysShowBorder;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        narrationElementOutput.add(NarratedElementType.TITLE, this.getMessage());
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (this.isFocused() || this.alwaysShowBorder) {
            int i = this.getX() - 4;
            int j = this.getY() - 4;
            int k = this.getWidth() + 8;
            int l = this.getHeight() + 8;
            int m = this.alwaysShowBorder ? (this.isFocused() ? -1 : -6250336) : -1;
            guiGraphics.fill(i + 1, j, i + k, j + l, 1426063360);
            guiGraphics.renderOutline(i, j, k, l, m);
        }

        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void playDownSound(SoundManager handler) {
    }
}


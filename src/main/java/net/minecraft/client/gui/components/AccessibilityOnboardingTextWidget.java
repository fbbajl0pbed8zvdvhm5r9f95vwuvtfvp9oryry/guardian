package net.minecraft.client.gui.components;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class AccessibilityOnboardingTextWidget extends MultiLineTextWidget {
    private static final int BORDER_COLOR_FOCUSED = -1;
    private static final int BORDER_COLOR = -6250336;
    private static final int BACKGROUND_COLOR = 1426063360;
    private static final int PADDING = 3;
    private static final int BORDER = 1;

    public AccessibilityOnboardingTextWidget(Font font, Component message, int maxWidth) {
        super(message, font);
        this.setMaxWidth(maxWidth);
        this.setCentered(true);
        this.active = true;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        narrationElementOutput.add(NarratedElementType.TITLE, this.getMessage());
    }

    @Override
    public void renderWidget(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        int i = this.getX() - 3;
        int j = this.getY() - 3;
        int k = this.getX() + this.getWidth() + 3;
        int l = this.getY() + this.getHeight() + 3;
        int m = this.isFocused() ? -1 : -6250336;
        fill(poseStack, i - 1, j - 1, i, l + 1, m);
        fill(poseStack, k, j - 1, k + 1, l + 1, m);
        fill(poseStack, i, j, k, j - 1, m);
        fill(poseStack, i, l, k, l + 1, m);
        fill(poseStack, i, j, k, l, 1426063360);
        super.renderWidget(poseStack, mouseX, mouseY, partialTick);
    }

    @Override
    public void playDownSound(SoundManager handler) {
    }
}


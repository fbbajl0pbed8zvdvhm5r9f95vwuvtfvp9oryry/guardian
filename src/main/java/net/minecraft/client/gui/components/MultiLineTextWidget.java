package net.minecraft.client.gui.components;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class MultiLineTextWidget extends AbstractWidget {
    private final MultiLineLabel multiLineLabel;
    private final int lineHeight;
    private final boolean centered;

    private MultiLineTextWidget(MultiLineLabel multiLineLabel, Font font, Component message, boolean centered) {
        super(0, 0, multiLineLabel.getWidth(), multiLineLabel.getLineCount() * 9, message);
        this.multiLineLabel = multiLineLabel;
        this.lineHeight = 9;
        this.centered = centered;
        this.active = false;
    }

    public static MultiLineTextWidget createCentered(int maxWidth, Font font, Component message) {
        MultiLineLabel multiLineLabel = MultiLineLabel.create(font, message, maxWidth);
        return new MultiLineTextWidget(multiLineLabel, font, message, true);
    }

    public static MultiLineTextWidget create(int maxWidth, Font font, Component message) {
        MultiLineLabel multiLineLabel = MultiLineLabel.create(font, message, maxWidth);
        return new MultiLineTextWidget(multiLineLabel, font, message, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        if (this.centered) {
            this.multiLineLabel.renderCentered(poseStack, this.getX() + this.getWidth() / 2, this.getY(), this.lineHeight, 16777215);
        } else {
            this.multiLineLabel.renderLeftAligned(poseStack, this.getX(), this.getY(), this.lineHeight, 16777215);
        }
    }
}


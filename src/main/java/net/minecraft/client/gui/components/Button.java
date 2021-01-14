package net.minecraft.client.gui.components;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class Button extends AbstractButton {
    public static final Button.OnTooltip NO_TOOLTIP = (button, poseStack, mouseX, mouseY) -> {};
    protected final Button.OnPress onPress;
    protected final Button.OnTooltip onTooltip;

    public Button(int x, int y, int width, int height, Component message, Button.OnPress onPress) {
        this(x, y, width, height, message, onPress, NO_TOOLTIP);
    }

    public Button(int x, int y, int width, int height, Component message, Button.OnPress onPress, Button.OnTooltip onTooltip) {
        super(x, y, width, height, message);
        this.onPress = onPress;
        this.onTooltip = onTooltip;
    }

    @Override
    public void onPress() {
        this.onPress.onPress(this);
    }

    @Override
    public void renderButton(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        super.renderButton(matrixStack, mouseX, mouseY, partialTicks);
        if (this.isHovered()) {
            this.renderToolTip(matrixStack, mouseX, mouseY);
        }
    }

    @Override
    public void renderToolTip(PoseStack matrixStack, int mouseX, int mouseY) {
        this.onTooltip.onTooltip(this, matrixStack, mouseX, mouseY);
    }

    @Environment(EnvType.CLIENT)
    public interface OnPress {
        void onPress(Button button);
    }

    @Environment(EnvType.CLIENT)
    public interface OnTooltip {
        void onTooltip(Button button, PoseStack poseStack, int mouseX, int mouseY);
    }
}


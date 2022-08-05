package net.minecraft.client.gui.components;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class Button extends AbstractButton {
    public static final Button.OnTooltip NO_TOOLTIP = (button, poseStack, mouseX, mouseY) -> {};
    public static final int SMALL_WIDTH = 120;
    public static final int DEFAULT_WIDTH = 150;
    public static final int DEFAULT_HEIGHT = 20;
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
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        super.renderButton(poseStack, mouseX, mouseY, partialTick);
        if (this.isHoveredOrFocused()) {
            this.renderToolTip(poseStack, mouseX, mouseY);
        }
    }

    @Override
    public void renderToolTip(PoseStack poseStack, int mouseX, int mouseY) {
        this.onTooltip.onTooltip(this, poseStack, mouseX, mouseY);
    }

    @Override
    public void updateNarration(NarrationElementOutput narrationElementOutput) {
        this.defaultButtonNarrationText(narrationElementOutput);
        this.onTooltip.narrateTooltip(contents -> narrationElementOutput.add(NarratedElementType.HINT, contents));
    }

    @Environment(EnvType.CLIENT)
    public interface OnPress {
        void onPress(Button button);
    }

    @Environment(EnvType.CLIENT)
    public interface OnTooltip {
        void onTooltip(Button button, PoseStack poseStack, int mouseX, int mouseY);

        default void narrateTooltip(Consumer<Component> contents) {
        }
    }
}


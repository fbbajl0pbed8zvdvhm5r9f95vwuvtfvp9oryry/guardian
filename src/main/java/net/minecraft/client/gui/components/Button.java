package net.minecraft.client.gui.components;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

@Environment(EnvType.CLIENT)
public class Button extends AbstractButton {
    public static final OnTooltip NO_TOOLTIP = (button, poseStack, i, j) -> {
    };
    public static final int SMALL_WIDTH = 120;
    public static final int DEFAULT_WIDTH = 150;
    public static final int DEFAULT_HEIGHT = 20;
    protected static final CreateNarration DEFAULT_NARRATION = (supplier) -> {
        return (MutableComponent)supplier.get();
    };
    protected final OnPress onPress;
    protected final OnTooltip onTooltip;
    protected final CreateNarration createNarration;

    public static Builder builder(Component component, OnPress onPress) {
        return new Builder(component, onPress);
    }

    protected Button(int i, int j, int k, int l, Component component, OnPress onPress, OnTooltip onTooltip, CreateNarration createNarration) {
        super(i, j, k, l, component);
        this.onPress = onPress;
        this.onTooltip = onTooltip;
        this.createNarration = createNarration;
    }

    public void onPress() {
        this.onPress.onPress(this);
    }

    protected MutableComponent createNarrationMessage() {
        return this.createNarration.createNarrationMessage(() -> {
            return super.createNarrationMessage();
        });
    }

    public void renderButton(PoseStack poseStack, int i, int j, float f) {
        super.renderButton(poseStack, i, j, f);
        if (this.isHoveredOrFocused()) {
            this.renderToolTip(poseStack, i, j);
        }

    }

    public void renderToolTip(PoseStack poseStack, int i, int j) {
        this.onTooltip.onTooltip(this, poseStack, i, j);
    }

    public void updateNarration(NarrationElementOutput narrationElementOutput) {
        this.defaultButtonNarrationText(narrationElementOutput);
        this.onTooltip.narrateTooltip((component) -> {
            narrationElementOutput.add(NarratedElementType.HINT, component);
        });
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private final Component message;
        private final OnPress onPress;
        private OnTooltip onTooltip;
        private int x;
        private int y;
        private int width;
        private int height;
        private CreateNarration createNarration;

        public Builder(Component component, OnPress onPress) {
            this.onTooltip = Button.NO_TOOLTIP;
            this.width = 150;
            this.height = 20;
            this.createNarration = Button.DEFAULT_NARRATION;
            this.message = component;
            this.onPress = onPress;
        }

        public Builder pos(int i, int j) {
            this.x = i;
            this.y = j;
            return this;
        }

        public Builder width(int i) {
            this.width = i;
            return this;
        }

        public Builder size(int i, int j) {
            this.width = i;
            this.height = j;
            return this;
        }

        public Builder bounds(int i, int j, int k, int l) {
            return this.pos(i, j).size(k, l);
        }

        public Builder tooltip(OnTooltip onTooltip) {
            this.onTooltip = onTooltip;
            return this;
        }

        public Builder createNarration(CreateNarration createNarration) {
            this.createNarration = createNarration;
            return this;
        }

        public Button build() {
            return new Button(this.x, this.y, this.width, this.height, this.message, this.onPress, this.onTooltip, this.createNarration);
        }
    }

    @Environment(EnvType.CLIENT)
    public interface OnPress {
        void onPress(Button var1);
    }

    @Environment(EnvType.CLIENT)
    public interface OnTooltip {
        void onTooltip(Button var1, PoseStack var2, int var3, int var4);

        default void narrateTooltip(Consumer<Component> consumer) {
        }
    }

    @Environment(EnvType.CLIENT)
    public interface CreateNarration {
        MutableComponent createNarrationMessage(Supplier<MutableComponent> var1);
    }
}


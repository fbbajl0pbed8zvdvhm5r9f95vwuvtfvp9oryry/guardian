package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4185$class_5316;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class ButtonWidget extends AbstractPressableButtonWidget {
    public static final class_4185$class_5316 field_25035 = (buttonWidget, matrixStack, i, j) -> {};
    protected final ButtonWidget.PressAction onPress;
    protected final class_4185$class_5316 field_25036;

    public ButtonWidget(int x, int y, int width, int height, Text message, ButtonWidget.PressAction onPress) {
        this(x, y, width, height, message, onPress, field_25035);
    }

    public ButtonWidget(int i, int j, int k, int l, Text text, ButtonWidget.PressAction pressAction, class_4185$class_5316 lvt7) {
        super(i, j, k, l, text);
        this.onPress = pressAction;
        this.field_25036 = lvt7;
    }

    @Override
    public void onPress() {
        this.onPress.onPress(this);
    }

    @Override
    public void renderButton(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        super.renderButton(matrices, mouseX, mouseY, delta);
        if (this.isHovered()) {
            this.renderToolTip(matrices, mouseX, mouseY);
        }
    }

    @Override
    public void renderToolTip(MatrixStack matrixStack, int i, int j) {
        this.field_25036.onTooltip(this, matrixStack, i, j);
    }

    @Environment(EnvType.CLIENT)
    public interface PressAction {
        void onPress(ButtonWidget button);
    }
}


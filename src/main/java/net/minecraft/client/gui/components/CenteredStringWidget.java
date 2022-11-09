package net.minecraft.client.gui.components;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class CenteredStringWidget extends AbstractWidget {
    private int color;
    private final Font font;

    public CenteredStringWidget(Component component, Font font) {
        int var10003 = font.width(component.getVisualOrderText());
        Objects.requireNonNull(font);
        this(0, 0, var10003, 9, component, font);
    }

    public CenteredStringWidget(int i, int j, Component component, Font font) {
        this(0, 0, i, j, component, font);
    }

    public CenteredStringWidget(int i, int j, int k, int l, Component component, Font font) {
        super(i, j, k, l, component);
        this.color = 16777215;
        this.font = font;
    }

    public CenteredStringWidget color(int i) {
        this.color = i;
        return this;
    }

    public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    public boolean changeFocus(boolean bl) {
        return false;
    }

    public void renderButton(PoseStack poseStack, int i, int j, float f) {
        Font var10001 = this.font;
        Component var10002 = this.getMessage();
        int var10003 = this.getX() + this.getWidth() / 2;
        int var10004 = this.getY();
        int var10005 = this.getHeight();
        Objects.requireNonNull(this.font);
        drawCenteredString(poseStack, var10001, var10002, var10003, var10004 + (var10005 - 9) / 2, this.color);
    }
}


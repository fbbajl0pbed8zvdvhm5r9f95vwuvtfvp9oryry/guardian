package net.minecraft.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class SpacerWidget extends AbstractWidget {
    public SpacerWidget(int width, int height) {
        this(0, 0, width, height);
    }

    public SpacerWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    @Override
    public boolean changeFocus(boolean focus) {
        return false;
    }

    public static AbstractWidget width(int width) {
        return new SpacerWidget(width, 0);
    }

    public static AbstractWidget height(int height) {
        return new SpacerWidget(0, height);
    }
}


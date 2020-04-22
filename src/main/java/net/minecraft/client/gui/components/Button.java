package net.minecraft.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class Button extends AbstractButton {
    protected final OnPress onPress;

    public Button(int i, int j, int k, int l, Component component, OnPress onPress) {
        super(i, j, k, l, component);
        this.onPress = onPress;
    }

    public void onPress() {
        this.onPress.onPress(this);
    }

    @Environment(EnvType.CLIENT)
    public interface OnPress {
        void onPress(Button var1);
    }
}


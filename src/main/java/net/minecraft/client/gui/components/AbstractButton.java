package net.minecraft.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public abstract class AbstractButton extends AbstractWidget {
    public AbstractButton(int i, int j, int k, int l, Component component) {
        super(i, j, k, l, component);
    }

    public abstract void onPress();

    @Override
    public void onClick(double mouseX, double mouseY) {
        this.onPress();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.active || !this.visible) {
            return false;
        }

        if (keyCode != 257 && keyCode != 32 && keyCode != 335) {
            return false;
        }

        this.playDownSound(Minecraft.getInstance().getSoundManager());
        this.onPress();
        return true;
    }
}


package net.minecraft.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface GuiEventListener {
    default void mouseMoved(double d, double e) {
    }

    default boolean mouseClicked(double d, double e, int i) {
        return false;
    }

    default boolean mouseReleased(double d, double e, int i) {
        return false;
    }

    default boolean mouseDragged(double d, double e, int i, double f, double g) {
        return false;
    }

    default boolean mouseScrolled(double d, double e, double f) {
        return false;
    }

    default boolean keyPressed(int i, int j, int k) {
        return false;
    }

    default boolean keyReleased(int i, int j, int k) {
        return false;
    }

    default boolean charTyped(char c, int i) {
        return false;
    }

    default boolean m_92379633(boolean bl) {
        return false;
    }

    default void changeFocus(boolean bl, boolean bl2) {
        if (bl2) {
            this.m_92379633(bl);
        }
    }

    default boolean m_09071144() {
        return true;
    }

    default boolean m_74503738(double d, double e) {
        return false;
    }
}


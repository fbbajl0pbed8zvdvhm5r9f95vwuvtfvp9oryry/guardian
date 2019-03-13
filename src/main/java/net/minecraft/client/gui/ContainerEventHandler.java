package net.minecraft.client.gui;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ContainerEventHandler extends GuiEventListener {
    @Nullable
    GuiEventListener getFocused();

    @Override
    default boolean mouseClicked(double d, double e, int i) {
        GuiEventListener guiEventListener = this.m_60825575(d, e);
        return guiEventListener != null && guiEventListener.mouseClicked(d, e, i);
    }

    @Override
    default boolean mouseReleased(double d, double e, int i) {
        GuiEventListener guiEventListener = this.m_60825575(d, e);
        return guiEventListener != null && guiEventListener.mouseReleased(d, e, i);
    }

    @Override
    default boolean mouseDragged(double d, double e, int i, double f, double g) {
        GuiEventListener guiEventListener = this.m_60825575(d, e);
        return guiEventListener != null && guiEventListener.mouseDragged(d, e, i, f, g);
    }

    @Override
    default boolean mouseScrolled(double d, double e, double f) {
        GuiEventListener guiEventListener = this.m_60825575(d, e);
        return guiEventListener != null && guiEventListener.mouseScrolled(d, e, f);
    }

    @Override
    default boolean keyPressed(int i, int j, int k) {
        return this.getFocused() != null && this.getFocused().keyPressed(i, j, k);
    }

    @Override
    default boolean keyReleased(int i, int j, int k) {
        return this.getFocused() != null && this.getFocused().keyReleased(i, j, k);
    }

    @Override
    default boolean charTyped(char c, int i) {
        return this.getFocused() != null && this.getFocused().charTyped(c, i);
    }
}


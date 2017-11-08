package net.minecraft.client.gui;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class AbstractContainerEventHandler extends GuiElement implements ContainerEventHandler {
    @Nullable
    private GuiEventListener focused;
    private boolean dragging;

    protected abstract List<? extends GuiEventListener> children();

    protected final boolean isDragging() {
        return this.dragging;
    }

    protected final void setDragging(boolean bl) {
        this.dragging = bl;
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.focused;
    }

    protected void setFocused(@Nullable GuiEventListener guiEventListener) {
        this.focused = guiEventListener;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        for (GuiEventListener guiEventListener : this.children()) {
            boolean bl = guiEventListener.mouseClicked(d, e, i);
            if (bl) {
                this.setFocused(guiEventListener);
                if (i == 0) {
                    this.setDragging(true);
                }

                return true;
            }
        }

        return false;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        return ContainerEventHandler.super.keyPressed(i, j, k);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.getFocused() != null && this.isDragging() && i == 0 ? this.getFocused().mouseDragged(d, e, i, f, g) : false;
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        this.setDragging(false);
        return ContainerEventHandler.super.mouseReleased(d, e, i);
    }
}


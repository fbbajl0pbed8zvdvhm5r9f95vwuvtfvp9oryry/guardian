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

    private final boolean isDragging() {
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
                this.m_46202380(guiEventListener);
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

    public void m_46202380(@Nullable GuiEventListener guiEventListener) {
        this.m_06208233(guiEventListener, this.children().indexOf(this.getFocused()));
    }

    public void m_71047911() {
        int i = this.children().indexOf(this.getFocused());
        int j = i == -1 ? 0 : (i + 1) % this.children().size();
        this.m_06208233(this.m_86511618(j), i);
    }

    @Nullable
    private GuiEventListener m_86511618(int i) {
        List<? extends GuiEventListener> list = this.children();
        int j = list.size();

        for (int k = 0; k < j; k++) {
            GuiEventListener guiEventListener = list.get((i + k) % j);
            if (guiEventListener.m_09071144()) {
                return guiEventListener;
            }
        }

        return null;
    }

    private void m_06208233(@Nullable GuiEventListener guiEventListener, int i) {
        GuiEventListener guiEventListener2 = i == -1 ? null : this.children().get(i);
        if (guiEventListener2 != guiEventListener) {
            if (guiEventListener2 != null) {
                guiEventListener2.changeFocus(false);
            }

            if (guiEventListener != null) {
                guiEventListener.changeFocus(true);
            }

            this.setFocused(guiEventListener);
        }
    }
}


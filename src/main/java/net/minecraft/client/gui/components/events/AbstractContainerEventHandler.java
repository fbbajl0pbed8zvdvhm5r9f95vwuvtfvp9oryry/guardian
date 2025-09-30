package net.minecraft.client.gui.components.events;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class AbstractContainerEventHandler implements ContainerEventHandler {
    @Nullable
    private GuiEventListener focused;
    private boolean isDragging;

    /**
     * {@return {@code true} if the GUI element is dragging, {@code false} otherwise}
     */
    @Override
    public final boolean isDragging() {
        return this.isDragging;
    }

    /**
     * Sets if the GUI element is dragging or not.
     * 
     * @param dragging the dragging state of the GUI element.
     */
    @Override
    public final void setDragging(boolean dragging) {
        this.isDragging = dragging;
    }

    /**
     * Gets the focused GUI element.
     */
    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.focused;
    }

    /**
     * Sets the focus state of the GUI element.
     * 
     * @param listener the focused GUI element.
     */
    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        if (this.focused != listener) {
            if (this.focused != null) {
                this.focused.setFocused(false);
            }

            if (listener != null) {
                listener.setFocused(true);
            }

            this.focused = listener;
        }
    }
}


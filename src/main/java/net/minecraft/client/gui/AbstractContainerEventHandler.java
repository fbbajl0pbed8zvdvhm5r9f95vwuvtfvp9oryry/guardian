package net.minecraft.client.gui;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_90515743;

@Environment(EnvType.CLIENT)
public abstract class AbstractContainerEventHandler extends GuiElement implements C_90515743 {
    @Nullable
    private GuiEventListener focused;
    private boolean dragging;

    @Override
    public final boolean isDragging() {
        return this.dragging;
    }

    @Override
    public final void setDragging(boolean bl) {
        this.dragging = bl;
    }

    @Nullable
    @Override
    public GuiEventListener m_47978329() {
        return this.focused;
    }

    @Override
    public void setFocused(@Nullable GuiEventListener guiEventListener) {
        this.focused = guiEventListener;
    }
}


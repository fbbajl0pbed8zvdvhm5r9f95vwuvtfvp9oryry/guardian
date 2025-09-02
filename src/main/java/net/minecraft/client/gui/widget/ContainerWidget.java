package net.minecraft.client.gui.widget;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11909;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.navigation.GuiNavigation;
import net.minecraft.client.gui.navigation.GuiNavigationPath;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public abstract class ContainerWidget extends ScrollableWidget implements ParentElement {
    @Nullable
    private Element focusedElement;
    private boolean dragging;

    public ContainerWidget(int i, int j, int k, int l, Text text) {
        super(i, j, k, l, text);
    }

    @Override
    public final boolean isDragging() {
        return this.dragging;
    }

    @Override
    public final void setDragging(boolean dragging) {
        this.dragging = dragging;
    }

    @Nullable
    @Override
    public Element getFocused() {
        return this.focusedElement;
    }

    @Override
    public void setFocused(@Nullable Element focused) {
        if (this.focusedElement != null) {
            this.focusedElement.setFocused(false);
        }

        if (focused != null) {
            focused.setFocused(true);
        }

        this.focusedElement = focused;
    }

    @Nullable
    @Override
    public GuiNavigationPath getNavigationPath(GuiNavigation navigation) {
        return ParentElement.super.getNavigationPath(navigation);
    }

    @Override
    public boolean mouseClicked(class_11909 record, boolean bl) {
        boolean bl2 = this.checkScrollbarDragged(record);
        return ParentElement.super.mouseClicked(record, bl) || bl2;
    }

    @Override
    public boolean mouseReleased(class_11909 record) {
        super.mouseReleased(record);
        return ParentElement.super.mouseReleased(record);
    }

    @Override
    public boolean mouseDragged(class_11909 record, double d, double e) {
        super.mouseDragged(record, d, e);
        return ParentElement.super.mouseDragged(record, d, e);
    }

    @Override
    public boolean isFocused() {
        return ParentElement.super.isFocused();
    }

    @Override
    public void setFocused(boolean focused) {
        ParentElement.super.setFocused(focused);
    }
}


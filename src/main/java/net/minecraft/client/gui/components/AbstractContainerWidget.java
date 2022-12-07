package net.minecraft.client.gui.components;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationSupplier;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public abstract class AbstractContainerWidget extends AbstractWidget implements ContainerEventHandler {
    @Nullable
    private GuiEventListener focused;
    private boolean dragging;

    public AbstractContainerWidget(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        for (AbstractWidget abstractWidget : this.getContainedChildren()) {
            abstractWidget.render(poseStack, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        for (AbstractWidget abstractWidget : this.getContainedChildren()) {
            if (abstractWidget.isMouseOver(mouseX, mouseY)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        this.getContainedChildren().forEach(abstractWidget -> abstractWidget.mouseMoved(mouseX, mouseY));
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return this.getContainedChildren();
    }

    protected abstract List<? extends AbstractWidget> getContainedChildren();

    @Override
    public boolean isDragging() {
        return this.dragging;
    }

    @Override
    public void setDragging(boolean isDragging) {
        this.dragging = isDragging;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        boolean bl = false;

        for (AbstractWidget abstractWidget : this.getContainedChildren()) {
            if (abstractWidget.isMouseOver(mouseX, mouseY) && abstractWidget.mouseScrolled(mouseX, mouseY, delta)) {
                bl = true;
            }
        }

        return bl || super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean changeFocus(boolean focus) {
        return ContainerEventHandler.super.changeFocus(focus);
    }

    @Nullable
    protected GuiEventListener getHovered() {
        for (AbstractWidget abstractWidget : this.getContainedChildren()) {
            if (abstractWidget.isHovered) {
                return abstractWidget;
            }
        }

        return null;
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.focused;
    }

    @Override
    public void setFocused(@Nullable GuiEventListener focused) {
        this.focused = focused;
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        GuiEventListener guiEventListener = this.getHovered();
        if (guiEventListener != null) {
            if (guiEventListener instanceof NarrationSupplier narrationSupplier) {
                narrationSupplier.updateNarration(narrationElementOutput.nest());
            }
        } else {
            GuiEventListener guiEventListener2 = this.getFocused();
            if (guiEventListener2 != null && guiEventListener2 instanceof NarrationSupplier narrationSupplier2) {
                narrationSupplier2.updateNarration(narrationElementOutput.nest());
            }
        }
    }

    @Override
    public NarratableEntry.NarrationPriority narrationPriority() {
        if (this.isHovered || this.getHovered() != null) {
            return NarratableEntry.NarrationPriority.HOVERED;
        } else {
            return this.focused != null ? NarratableEntry.NarrationPriority.FOCUSED : super.narrationPriority();
        }
    }

    @Override
    public void setX(int x) {
        for (AbstractWidget abstractWidget : this.getContainedChildren()) {
            int i = abstractWidget.getX() + (x - this.getX());
            abstractWidget.setX(i);
        }

        super.setX(x);
    }

    @Override
    public void setY(int y) {
        for (AbstractWidget abstractWidget : this.getContainedChildren()) {
            int i = abstractWidget.getY() + (y - this.getY());
            abstractWidget.setY(i);
        }

        super.setY(y);
    }

    /**
     * Returns the first event listener that intersects with the mouse coordinates.
     */
    @Override
    public Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
        return ContainerEventHandler.super.getChildAt(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return ContainerEventHandler.super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return ContainerEventHandler.super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return ContainerEventHandler.super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Environment(EnvType.CLIENT)
    protected abstract static class AbstractChildWrapper {
        public final AbstractWidget child;
        public final LayoutSettings.LayoutSettingsImpl layoutSettings;

        protected AbstractChildWrapper(AbstractWidget child, LayoutSettings layoutSettings) {
            this.child = child;
            this.layoutSettings = layoutSettings.getExposed();
        }

        public int getHeight() {
            return this.child.getHeight() + this.layoutSettings.paddingTop + this.layoutSettings.paddingBottom;
        }

        public int getWidth() {
            return this.child.getWidth() + this.layoutSettings.paddingLeft + this.layoutSettings.paddingRight;
        }

        public void setX(int x, int width) {
            float f = this.layoutSettings.paddingLeft;
            float g = width - this.child.getWidth() - this.layoutSettings.paddingRight;
            int i = (int)Mth.lerp(this.layoutSettings.xAlignment, f, g);
            this.child.setX(i + x);
        }

        public void setY(int y, int height) {
            float f = this.layoutSettings.paddingTop;
            float g = height - this.child.getHeight() - this.layoutSettings.paddingBottom;
            int i = (int)Mth.lerp(this.layoutSettings.yAlignment, f, g);
            this.child.setY(i + y);
        }
    }
}


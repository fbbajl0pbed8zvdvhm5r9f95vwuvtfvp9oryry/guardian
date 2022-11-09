package net.minecraft.client.gui.components;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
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

    public AbstractContainerWidget(int i, int j, int k, int l, Component component) {
        super(i, j, k, l, component);
    }

    public void renderButton(PoseStack poseStack, int i, int j, float f) {
        Iterator var5 = this.getContainedChildren().iterator();

        while(var5.hasNext()) {
            AbstractWidget abstractWidget = (AbstractWidget)var5.next();
            abstractWidget.render(poseStack, i, j, f);
        }

    }

    public boolean isMouseOver(double d, double e) {
        Iterator var5 = this.getContainedChildren().iterator();

        AbstractWidget abstractWidget;
        do {
            if (!var5.hasNext()) {
                return false;
            }

            abstractWidget = (AbstractWidget)var5.next();
        } while(!abstractWidget.isMouseOver(d, e));

        return true;
    }

    public void mouseMoved(double d, double e) {
        this.getContainedChildren().forEach((abstractWidget) -> {
            abstractWidget.mouseMoved(d, e);
        });
    }

    public List<? extends GuiEventListener> children() {
        return this.getContainedChildren();
    }

    protected abstract List<? extends AbstractWidget> getContainedChildren();

    public boolean isDragging() {
        return this.dragging;
    }

    public void setDragging(boolean bl) {
        this.dragging = bl;
    }

    public boolean mouseScrolled(double d, double e, double f) {
        boolean bl = false;
        Iterator var8 = this.getContainedChildren().iterator();

        while(var8.hasNext()) {
            AbstractWidget abstractWidget = (AbstractWidget)var8.next();
            if (abstractWidget.isMouseOver(d, e) && abstractWidget.mouseScrolled(d, e, f)) {
                bl = true;
            }
        }

        return bl || super.mouseScrolled(d, e, f);
    }

    public boolean changeFocus(boolean bl) {
        return ContainerEventHandler.super.changeFocus(bl);
    }

    @Nullable
    protected GuiEventListener getHovered() {
        Iterator var1 = this.getContainedChildren().iterator();

        AbstractWidget abstractWidget;
        do {
            if (!var1.hasNext()) {
                return null;
            }

            abstractWidget = (AbstractWidget)var1.next();
        } while(!abstractWidget.isHovered);

        return abstractWidget;
    }

    @Nullable
    public GuiEventListener getFocused() {
        return this.focused;
    }

    public void setFocused(@Nullable GuiEventListener guiEventListener) {
        this.focused = guiEventListener;
    }

    public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        GuiEventListener guiEventListener = this.getHovered();
        if (guiEventListener != null) {
            if (guiEventListener instanceof NarrationSupplier) {
                NarrationSupplier narrationSupplier = (NarrationSupplier)guiEventListener;
                narrationSupplier.updateNarration(narrationElementOutput.nest());
            }
        } else {
            GuiEventListener guiEventListener2 = this.getFocused();
            if (guiEventListener2 != null && guiEventListener2 instanceof NarrationSupplier) {
                NarrationSupplier narrationSupplier2 = (NarrationSupplier)guiEventListener2;
                narrationSupplier2.updateNarration(narrationElementOutput.nest());
            }
        }

    }

    public NarratableEntry.NarrationPriority narrationPriority() {
        if (!this.isHovered && this.getHovered() == null) {
            return this.focused != null ? NarratableEntry.NarrationPriority.FOCUSED : super.narrationPriority();
        } else {
            return NarratableEntry.NarrationPriority.HOVERED;
        }
    }

    public void setX(int i) {
        Iterator var2 = this.getContainedChildren().iterator();

        while(var2.hasNext()) {
            AbstractWidget abstractWidget = (AbstractWidget)var2.next();
            int j = abstractWidget.getX() + (i - this.getX());
            abstractWidget.setX(j);
        }

        super.setX(i);
    }

    public void setY(int i) {
        Iterator var2 = this.getContainedChildren().iterator();

        while(var2.hasNext()) {
            AbstractWidget abstractWidget = (AbstractWidget)var2.next();
            int j = abstractWidget.getY() + (i - this.getY());
            abstractWidget.setY(j);
        }

        super.setY(i);
    }

    public Optional<GuiEventListener> getChildAt(double d, double e) {
        return ContainerEventHandler.super.getChildAt(d, e);
    }

    public boolean mouseClicked(double d, double e, int i) {
        return ContainerEventHandler.super.mouseClicked(d, e, i);
    }

    public boolean mouseReleased(double d, double e, int i) {
        return ContainerEventHandler.super.mouseReleased(d, e, i);
    }

    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return ContainerEventHandler.super.mouseDragged(d, e, i, f, g);
    }

    @Environment(EnvType.CLIENT)
    protected abstract static class AbstractChildWrapper {
        public final AbstractWidget child;
        public final LayoutSettings.LayoutSettingsImpl layoutSettings;

        protected AbstractChildWrapper(AbstractWidget abstractWidget, LayoutSettings layoutSettings) {
            this.child = abstractWidget;
            this.layoutSettings = layoutSettings.getExposed();
        }

        public int getHeight() {
            return this.child.getHeight() + this.layoutSettings.paddingTop + this.layoutSettings.paddingBottom;
        }

        public int getWidth() {
            return this.child.getWidth() + this.layoutSettings.paddingLeft + this.layoutSettings.paddingRight;
        }

        public void setX(int i, int j) {
            float f = (float)this.layoutSettings.paddingLeft;
            float g = (float)(j - this.child.getWidth() - this.layoutSettings.paddingRight);
            int k = (int)Mth.lerp(this.layoutSettings.xAlignment, f, g);
            this.child.setX(k + i);
        }

        public void setY(int i, int j) {
            float f = (float)this.layoutSettings.paddingTop;
            float g = (float)(j - this.child.getHeight() - this.layoutSettings.paddingBottom);
            int k = (int)Mth.lerp(this.layoutSettings.yAlignment, f, g);
            this.child.setY(k + i);
        }
    }
}


package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class FrameWidget extends AbstractContainerWidget {
    private final List<FrameWidget.ChildContainer> children = new ArrayList<>();
    private final List<AbstractWidget> containedChildrenView = Collections.unmodifiableList(
        Lists.transform(this.children, childContainer -> childContainer.child)
    );
    private int minWidth;
    private int minHeight;
    private final LayoutSettings defaultChildLayoutSettings = LayoutSettings.defaults().align(0.5F, 0.5F);

    public static FrameWidget withMinDimensions(int minWidth, int minHeight) {
        return new FrameWidget(0, 0, 0, 0).setMinDimensions(minWidth, minHeight);
    }

    public FrameWidget() {
        this(0, 0, 0, 0);
    }

    public FrameWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
    }

    public FrameWidget setMinDimensions(int minWidth, int minHeight) {
        return this.setMinWidth(minWidth).setMinHeight(minHeight);
    }

    public FrameWidget setMinHeight(int minHeight) {
        this.minHeight = minHeight;
        return this;
    }

    public FrameWidget setMinWidth(int minWidth) {
        this.minWidth = minWidth;
        return this;
    }

    public LayoutSettings newChildLayoutSettings() {
        return this.defaultChildLayoutSettings.copy();
    }

    public LayoutSettings defaultChildLayoutSetting() {
        return this.defaultChildLayoutSettings;
    }

    public void pack() {
        int i = this.minWidth;
        int j = this.minHeight;

        for (FrameWidget.ChildContainer childContainer : this.children) {
            i = Math.max(i, childContainer.getWidth());
            j = Math.max(j, childContainer.getHeight());
        }

        for (FrameWidget.ChildContainer childContainer2 : this.children) {
            childContainer2.setX(this.getX(), i);
            childContainer2.setY(this.getY(), j);
        }

        this.width = i;
        this.height = j;
    }

    public <T extends AbstractWidget> T addChild(T child) {
        return this.addChild(child, this.newChildLayoutSettings());
    }

    public <T extends AbstractWidget> T addChild(T child, LayoutSettings layoutSettings) {
        this.children.add(new FrameWidget.ChildContainer(child, layoutSettings));
        return child;
    }

    @Override
    protected List<AbstractWidget> getContainedChildren() {
        return this.containedChildrenView;
    }

    public static void centerInRectangle(AbstractWidget widget, int x, int y, int width, int height) {
        alignInRectangle(widget, x, y, width, height, 0.5F, 0.5F);
    }

    public static void alignInRectangle(AbstractWidget widget, int x, int y, int width, int height, float horizontalAlignment, float verticalAlignment) {
        alignInDimension(x, width, widget.getWidth(), widget::setX, horizontalAlignment);
        alignInDimension(y, height, widget.getHeight(), widget::setY, verticalAlignment);
    }

    public static void alignInDimension(int min, int max, int size, Consumer<Integer> setPosition, float alignment) {
        int i = (int)Mth.lerp(alignment, 0.0F, max - size);
        setPosition.accept(min + i);
    }

    @Environment(EnvType.CLIENT)
    static class ChildContainer extends AbstractContainerWidget.AbstractChildWrapper {
        protected ChildContainer(AbstractWidget abstractWidget, LayoutSettings layoutSettings) {
            super(abstractWidget, layoutSettings);
        }
    }
}


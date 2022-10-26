package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import com.mojang.math.Divisor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class LinearLayoutWidget extends AbstractContainerWidget {
    private final Orientation orientation;
    private final List<ChildContainer> children;
    private final List<AbstractWidget> containedChildrenView;
    private final LayoutSettings defaultChildLayoutSettings;

    public LinearLayoutWidget(int i, int j, Orientation orientation) {
        this(0, 0, i, j, orientation);
    }

    public LinearLayoutWidget(int i, int j, int k, int l, Orientation orientation) {
        super(i, j, k, l, Component.empty());
        this.children = new ArrayList();
        this.containedChildrenView = Collections.unmodifiableList(Lists.transform(this.children, (childContainer) -> {
            return childContainer.child;
        }));
        this.defaultChildLayoutSettings = LayoutSettings.defaults();
        this.orientation = orientation;
    }

    public void pack() {
        if (!this.children.isEmpty()) {
            int i = 0;
            int j = this.orientation.getSecondaryLength((AbstractWidget)this);

            ChildContainer childContainer;
            for(Iterator var3 = this.children.iterator(); var3.hasNext(); j = Math.max(j, this.orientation.getSecondaryLength(childContainer))) {
                childContainer = (ChildContainer)var3.next();
                i += this.orientation.getPrimaryLength(childContainer);
            }

            int k = this.orientation.getPrimaryLength((AbstractWidget)this) - i;
            int l = this.orientation.getPrimaryPosition(this);
            Iterator<ChildContainer> iterator = this.children.iterator();
            ChildContainer childContainer2 = (ChildContainer)iterator.next();
            this.orientation.setPrimaryPosition(childContainer2, l);
            l += this.orientation.getPrimaryLength(childContainer2);
            ChildContainer childContainer3;
            if (this.children.size() >= 2) {
                for(Divisor divisor = new Divisor(k, this.children.size() - 1); divisor.hasNext(); l += this.orientation.getPrimaryLength(childContainer3)) {
                    l += divisor.nextInt();
                    childContainer3 = (ChildContainer)iterator.next();
                    this.orientation.setPrimaryPosition(childContainer3, l);
                }
            }

            int m = this.orientation.getSecondaryPosition(this);
            Iterator var13 = this.children.iterator();

            while(var13.hasNext()) {
                ChildContainer childContainer4 = (ChildContainer)var13.next();
                this.orientation.setSecondaryPosition(childContainer4, m, j);
            }

            this.orientation.setSecondaryLength(this, j);
        }
    }

    protected List<? extends AbstractWidget> getContainedChildren() {
        return this.containedChildrenView;
    }

    public LayoutSettings newChildLayoutSettings() {
        return this.defaultChildLayoutSettings.copy();
    }

    public LayoutSettings defaultChildLayoutSetting() {
        return this.defaultChildLayoutSettings;
    }

    public <T extends AbstractWidget> T addChild(T abstractWidget) {
        return this.addChild(abstractWidget, this.newChildLayoutSettings());
    }

    public <T extends AbstractWidget> T addChild(T abstractWidget, LayoutSettings layoutSettings) {
        this.children.add(new ChildContainer(abstractWidget, layoutSettings));
        return abstractWidget;
    }

    @Environment(EnvType.CLIENT)
    public static enum Orientation {
        HORIZONTAL,
        VERTICAL;

        int getPrimaryLength(AbstractWidget abstractWidget) {
            int var10000;
            switch (this) {
                case HORIZONTAL:
                    var10000 = abstractWidget.getWidth();
                    break;
                case VERTICAL:
                    var10000 = abstractWidget.getHeight();
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        int getPrimaryLength(ChildContainer childContainer) {
            int var10000;
            switch (this) {
                case HORIZONTAL:
                    var10000 = childContainer.getWidth();
                    break;
                case VERTICAL:
                    var10000 = childContainer.getHeight();
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        int getSecondaryLength(AbstractWidget abstractWidget) {
            int var10000;
            switch (this) {
                case HORIZONTAL:
                    var10000 = abstractWidget.getHeight();
                    break;
                case VERTICAL:
                    var10000 = abstractWidget.getWidth();
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        int getSecondaryLength(ChildContainer childContainer) {
            int var10000;
            switch (this) {
                case HORIZONTAL:
                    var10000 = childContainer.getHeight();
                    break;
                case VERTICAL:
                    var10000 = childContainer.getWidth();
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        void setPrimaryPosition(ChildContainer childContainer, int i) {
            switch (this) {
                case HORIZONTAL:
                    childContainer.setX(i, childContainer.getWidth());
                    break;
                case VERTICAL:
                    childContainer.setY(i, childContainer.getHeight());
            }

        }

        void setSecondaryPosition(ChildContainer childContainer, int i, int j) {
            switch (this) {
                case HORIZONTAL:
                    childContainer.setY(i, j);
                    break;
                case VERTICAL:
                    childContainer.setX(i, j);
            }

        }

        int getPrimaryPosition(AbstractWidget abstractWidget) {
            int var10000;
            switch (this) {
                case HORIZONTAL:
                    var10000 = abstractWidget.getX();
                    break;
                case VERTICAL:
                    var10000 = abstractWidget.getY();
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        int getSecondaryPosition(AbstractWidget abstractWidget) {
            int var10000;
            switch (this) {
                case HORIZONTAL:
                    var10000 = abstractWidget.getY();
                    break;
                case VERTICAL:
                    var10000 = abstractWidget.getX();
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        void setSecondaryLength(AbstractWidget abstractWidget, int i) {
            switch (this) {
                case HORIZONTAL:
                    abstractWidget.height = i;
                    break;
                case VERTICAL:
                    abstractWidget.width = i;
            }

        }
    }

    @Environment(EnvType.CLIENT)
    private static class ChildContainer extends AbstractContainerWidget.AbstractChildWrapper {
        protected ChildContainer(AbstractWidget abstractWidget, LayoutSettings layoutSettings) {
            super(abstractWidget, layoutSettings);
        }
    }
}


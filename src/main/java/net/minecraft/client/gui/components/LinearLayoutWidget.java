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
    private final LinearLayoutWidget.Orientation orientation;
    private final List<LinearLayoutWidget.ChildContainer> children = new ArrayList<>();
    private final List<AbstractWidget> containedChildrenView = Collections.unmodifiableList(
        Lists.transform(this.children, childContainer -> childContainer.child)
    );
    private final LayoutSettings defaultChildLayoutSettings = LayoutSettings.defaults();

    public LinearLayoutWidget(int width, int height, LinearLayoutWidget.Orientation orientation) {
        this(0, 0, width, height, orientation);
    }

    public LinearLayoutWidget(int x, int y, int width, int height, LinearLayoutWidget.Orientation orientation) {
        super(x, y, width, height, Component.empty());
        this.orientation = orientation;
    }

    public void pack() {
        if (!this.children.isEmpty()) {
            int i = 0;
            int j = this.orientation.getSecondaryLength(this);

            for (LinearLayoutWidget.ChildContainer childContainer : this.children) {
                i += this.orientation.getPrimaryLength(childContainer);
                j = Math.max(j, this.orientation.getSecondaryLength(childContainer));
            }

            int k = this.orientation.getPrimaryLength(this) - i;
            int l = this.orientation.getPrimaryPosition(this);
            Iterator<LinearLayoutWidget.ChildContainer> iterator = this.children.iterator();
            LinearLayoutWidget.ChildContainer childContainer2 = iterator.next();
            this.orientation.setPrimaryPosition(childContainer2, l);
            l += this.orientation.getPrimaryLength(childContainer2);
            if (this.children.size() >= 2) {
                Divisor divisor = new Divisor(k, this.children.size() - 1);

                while (divisor.hasNext()) {
                    l += divisor.nextInt();
                    LinearLayoutWidget.ChildContainer childContainer3 = iterator.next();
                    this.orientation.setPrimaryPosition(childContainer3, l);
                    l += this.orientation.getPrimaryLength(childContainer3);
                }
            }

            int m = this.orientation.getSecondaryPosition(this);

            for (LinearLayoutWidget.ChildContainer childContainer4 : this.children) {
                this.orientation.setSecondaryPosition(childContainer4, m, j);
            }

            this.orientation.setSecondaryLength(this, j);
        }
    }

    @Override
    protected List<? extends AbstractWidget> getContainedChildren() {
        return this.containedChildrenView;
    }

    public LayoutSettings newChildLayoutSettings() {
        return this.defaultChildLayoutSettings.copy();
    }

    public LayoutSettings defaultChildLayoutSetting() {
        return this.defaultChildLayoutSettings;
    }

    public <T extends AbstractWidget> T addChild(T child) {
        return this.addChild(child, this.newChildLayoutSettings());
    }

    public <T extends AbstractWidget> T addChild(T child, LayoutSettings layoutSettings) {
        this.children.add(new LinearLayoutWidget.ChildContainer(child, layoutSettings));
        return child;
    }

    @Environment(EnvType.CLIENT)
    static class ChildContainer extends AbstractContainerWidget.AbstractChildWrapper {
        protected ChildContainer(AbstractWidget abstractWidget, LayoutSettings layoutSettings) {
            super(abstractWidget, layoutSettings);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Orientation {
        HORIZONTAL,
        VERTICAL;

        int getPrimaryLength(AbstractWidget widget) {
            return switch (this) {
                case HORIZONTAL -> widget.getWidth();
                case VERTICAL -> widget.getHeight();
            };
        }

        int getPrimaryLength(LinearLayoutWidget.ChildContainer container) {
            return switch (this) {
                case HORIZONTAL -> container.getWidth();
                case VERTICAL -> container.getHeight();
            };
        }

        int getSecondaryLength(AbstractWidget widget) {
            return switch (this) {
                case HORIZONTAL -> widget.getHeight();
                case VERTICAL -> widget.getWidth();
            };
        }

        int getSecondaryLength(LinearLayoutWidget.ChildContainer container) {
            return switch (this) {
                case HORIZONTAL -> container.getHeight();
                case VERTICAL -> container.getWidth();
            };
        }

        void setPrimaryPosition(LinearLayoutWidget.ChildContainer container, int position) {
            switch (this) {
                case HORIZONTAL:
                    container.setX(position, container.getWidth());
                    break;
                case VERTICAL:
                    container.setY(position, container.getHeight());
            }
        }

        void setSecondaryPosition(LinearLayoutWidget.ChildContainer container, int position, int size) {
            switch (this) {
                case HORIZONTAL:
                    container.setY(position, size);
                    break;
                case VERTICAL:
                    container.setX(position, size);
            }
        }

        int getPrimaryPosition(AbstractWidget widget) {
            return switch (this) {
                case HORIZONTAL -> widget.getX();
                case VERTICAL -> widget.getY();
            };
        }

        int getSecondaryPosition(AbstractWidget widget) {
            return switch (this) {
                case HORIZONTAL -> widget.getY();
                case VERTICAL -> widget.getX();
            };
        }

        void setSecondaryLength(AbstractWidget widget, int length) {
            switch (this) {
                case HORIZONTAL:
                    widget.height = length;
                    break;
                case VERTICAL:
                    widget.width = length;
            }
        }
    }
}


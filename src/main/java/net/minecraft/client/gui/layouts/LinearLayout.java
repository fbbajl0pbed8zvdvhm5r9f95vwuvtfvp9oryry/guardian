package net.minecraft.client.gui.layouts;

import com.mojang.math.Divisor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LinearLayout extends AbstractLayout {
    private final LinearLayout.Orientation orientation;
    private final List<LinearLayout.ChildContainer> children = new ArrayList<>();
    private final LayoutSettings defaultChildLayoutSettings = LayoutSettings.defaults();

    public LinearLayout(int width, int height, LinearLayout.Orientation orientation) {
        this(0, 0, width, height, orientation);
    }

    public LinearLayout(int x, int y, int width, int height, LinearLayout.Orientation orientation) {
        super(x, y, width, height);
        this.orientation = orientation;
    }

    @Override
    public void arrangeElements() {
        super.arrangeElements();
        if (!this.children.isEmpty()) {
            int i = 0;
            int j = this.orientation.getSecondaryLength(this);

            for (LinearLayout.ChildContainer childContainer : this.children) {
                i += this.orientation.getPrimaryLength(childContainer);
                j = Math.max(j, this.orientation.getSecondaryLength(childContainer));
            }

            int k = this.orientation.getPrimaryLength(this) - i;
            int l = this.orientation.getPrimaryPosition(this);
            Iterator<LinearLayout.ChildContainer> iterator = this.children.iterator();
            LinearLayout.ChildContainer childContainer2 = iterator.next();
            this.orientation.setPrimaryPosition(childContainer2, l);
            l += this.orientation.getPrimaryLength(childContainer2);
            if (this.children.size() >= 2) {
                Divisor divisor = new Divisor(k, this.children.size() - 1);

                while (divisor.hasNext()) {
                    l += divisor.nextInt();
                    LinearLayout.ChildContainer childContainer3 = iterator.next();
                    this.orientation.setPrimaryPosition(childContainer3, l);
                    l += this.orientation.getPrimaryLength(childContainer3);
                }
            }

            int m = this.orientation.getSecondaryPosition(this);

            for (LinearLayout.ChildContainer childContainer4 : this.children) {
                this.orientation.setSecondaryPosition(childContainer4, m, j);
            }

            switch (this.orientation) {
                case HORIZONTAL:
                    this.height = j;
                    break;
                case VERTICAL:
                    this.width = j;
            }
        }
    }

    @Override
    public void visitChildren(Consumer<LayoutElement> consumer) {
        this.children.forEach(childContainer -> consumer.accept(childContainer.child));
    }

    public LayoutSettings newChildLayoutSettings() {
        return this.defaultChildLayoutSettings.copy();
    }

    public LayoutSettings defaultChildLayoutSetting() {
        return this.defaultChildLayoutSettings;
    }

    public <T extends LayoutElement> T addChild(T child) {
        return this.addChild(child, this.newChildLayoutSettings());
    }

    public <T extends LayoutElement> T addChild(T child, LayoutSettings layoutSettings) {
        this.children.add(new LinearLayout.ChildContainer(child, layoutSettings));
        return child;
    }

    @Environment(EnvType.CLIENT)
    static class ChildContainer extends AbstractLayout.AbstractChildWrapper {
        protected ChildContainer(LayoutElement layoutElement, LayoutSettings layoutSettings) {
            super(layoutElement, layoutSettings);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Orientation {
        HORIZONTAL,
        VERTICAL;

        int getPrimaryLength(LayoutElement element) {
            return switch (this) {
                case HORIZONTAL -> element.getWidth();
                case VERTICAL -> element.getHeight();
            };
        }

        int getPrimaryLength(LinearLayout.ChildContainer cotainer) {
            return switch (this) {
                case HORIZONTAL -> cotainer.getWidth();
                case VERTICAL -> cotainer.getHeight();
            };
        }

        int getSecondaryLength(LayoutElement element) {
            return switch (this) {
                case HORIZONTAL -> element.getHeight();
                case VERTICAL -> element.getWidth();
            };
        }

        int getSecondaryLength(LinearLayout.ChildContainer container) {
            return switch (this) {
                case HORIZONTAL -> container.getHeight();
                case VERTICAL -> container.getWidth();
            };
        }

        void setPrimaryPosition(LinearLayout.ChildContainer container, int primaryPosition) {
            switch (this) {
                case HORIZONTAL:
                    container.setX(primaryPosition, container.getWidth());
                    break;
                case VERTICAL:
                    container.setY(primaryPosition, container.getHeight());
            }
        }

        void setSecondaryPosition(LinearLayout.ChildContainer container, int secondaryPosition, int secondaryLength) {
            switch (this) {
                case HORIZONTAL:
                    container.setY(secondaryPosition, secondaryLength);
                    break;
                case VERTICAL:
                    container.setX(secondaryPosition, secondaryLength);
            }
        }

        int getPrimaryPosition(LayoutElement element) {
            return switch (this) {
                case HORIZONTAL -> element.getX();
                case VERTICAL -> element.getY();
            };
        }

        int getSecondaryPosition(LayoutElement element) {
            return switch (this) {
                case HORIZONTAL -> element.getY();
                case VERTICAL -> element.getX();
            };
        }
    }
}


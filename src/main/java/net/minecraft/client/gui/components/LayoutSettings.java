package net.minecraft.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface LayoutSettings {
    LayoutSettings padding(int var1);

    LayoutSettings padding(int var1, int var2);

    LayoutSettings padding(int var1, int var2, int var3, int var4);

    LayoutSettings paddingLeft(int var1);

    LayoutSettings paddingTop(int var1);

    LayoutSettings paddingRight(int var1);

    LayoutSettings paddingBottom(int var1);

    LayoutSettings paddingHorizontal(int var1);

    LayoutSettings paddingVertical(int var1);

    LayoutSettings align(float var1, float var2);

    LayoutSettings alignHorizontally(float var1);

    LayoutSettings alignVertically(float var1);

    default LayoutSettings alignHorizontallyLeft() {
        return this.alignHorizontally(0.0F);
    }

    default LayoutSettings alignHorizontallyCenter() {
        return this.alignHorizontally(0.5F);
    }

    default LayoutSettings alignHorizontallyRight() {
        return this.alignHorizontally(1.0F);
    }

    default LayoutSettings alignVerticallyTop() {
        return this.alignVertically(0.0F);
    }

    default LayoutSettings alignVerticallyMiddle() {
        return this.alignVertically(0.5F);
    }

    default LayoutSettings alignVerticallyBottom() {
        return this.alignVertically(1.0F);
    }

    LayoutSettings copy();

    LayoutSettingsImpl getExposed();

    static LayoutSettings defaults() {
        return new LayoutSettingsImpl();
    }

    @Environment(EnvType.CLIENT)
    public static class LayoutSettingsImpl implements LayoutSettings {
        public int paddingLeft;
        public int paddingTop;
        public int paddingRight;
        public int paddingBottom;
        public float xAlignment;
        public float yAlignment;

        public LayoutSettingsImpl() {
        }

        public LayoutSettingsImpl(LayoutSettingsImpl layoutSettingsImpl) {
            this.paddingLeft = layoutSettingsImpl.paddingLeft;
            this.paddingTop = layoutSettingsImpl.paddingTop;
            this.paddingRight = layoutSettingsImpl.paddingRight;
            this.paddingBottom = layoutSettingsImpl.paddingBottom;
            this.xAlignment = layoutSettingsImpl.xAlignment;
            this.yAlignment = layoutSettingsImpl.yAlignment;
        }

        public LayoutSettingsImpl padding(int i) {
            return this.padding(i, i);
        }

        public LayoutSettingsImpl padding(int i, int j) {
            return this.paddingHorizontal(i).paddingVertical(j);
        }

        public LayoutSettingsImpl padding(int i, int j, int k, int l) {
            return this.paddingLeft(i).paddingRight(k).paddingTop(j).paddingBottom(l);
        }

        public LayoutSettingsImpl paddingLeft(int i) {
            this.paddingLeft = i;
            return this;
        }

        public LayoutSettingsImpl paddingTop(int i) {
            this.paddingTop = i;
            return this;
        }

        public LayoutSettingsImpl paddingRight(int i) {
            this.paddingRight = i;
            return this;
        }

        public LayoutSettingsImpl paddingBottom(int i) {
            this.paddingBottom = i;
            return this;
        }

        public LayoutSettingsImpl paddingHorizontal(int i) {
            return this.paddingLeft(i).paddingRight(i);
        }

        public LayoutSettingsImpl paddingVertical(int i) {
            return this.paddingTop(i).paddingBottom(i);
        }

        public LayoutSettingsImpl align(float f, float g) {
            this.xAlignment = f;
            this.yAlignment = g;
            return this;
        }

        public LayoutSettingsImpl alignHorizontally(float f) {
            this.xAlignment = f;
            return this;
        }

        public LayoutSettingsImpl alignVertically(float f) {
            this.yAlignment = f;
            return this;
        }

        public LayoutSettingsImpl copy() {
            return new LayoutSettingsImpl(this);
        }

        public LayoutSettingsImpl getExposed() {
            return this;
        }
    }
}


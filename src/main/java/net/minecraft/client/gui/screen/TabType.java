package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
enum TabType {
    ABOVE(0, 0, 28, 32, 8),
    BELOW(84, 0, 28, 32, 8),
    LEFT(0, 64, 32, 28, 5),
    RIGHT(96, 64, 32, 28, 5);

    public static final int MAX;
    private final int u;
    private final int v;
    private final int width;
    private final int height;
    private final int max;

    TabType(int i, int j, int k, int l, int m) {
        this.u = i;
        this.v = j;
        this.width = k;
        this.height = l;
        this.max = m;
    }

    public int max() {
        return this.max;
    }

    public void render(GuiElement guiElement, int i, int j, boolean bl, int k) {
        int l = this.u;
        if (k > 0) {
            l += this.width;
        }

        if (k == this.max - 1) {
            l += this.width;
        }

        int m = bl ? this.v + this.height : this.v;
        guiElement.drawTexture(i + this.getX(k), j + this.getY(k), l, m, this.width, this.height);
    }

    public void renderIcon(int i, int j, int k, ItemRenderer itemRenderer, ItemStack itemStack) {
        int l = i + this.getX(k);
        int m = j + this.getY(k);
        switch (this) {
            case ABOVE:
                l += 6;
                m += 9;
                break;
            case BELOW:
                l += 6;
                m += 6;
                break;
            case LEFT:
                l += 10;
                m += 5;
                break;
            case RIGHT:
                l += 6;
                m += 5;
        }

        itemRenderer.renderGuiItem(null, itemStack, l, m);
    }

    public int getX(int i) {
        switch (this) {
            case ABOVE:
                return (this.width + 4) * i;
            case BELOW:
                return (this.width + 4) * i;
            case LEFT:
                return -this.width + 4;
            case RIGHT:
                return 248;
            default:
                throw new UnsupportedOperationException("Don't know what this tab type is!" + this);
        }
    }

    public int getY(int i) {
        switch (this) {
            case ABOVE:
                return -this.height + 4;
            case BELOW:
                return 136;
            case LEFT:
                return this.height * i;
            case RIGHT:
                return this.height * i;
            default:
                throw new UnsupportedOperationException("Don't know what this tab type is!" + this);
        }
    }

    public boolean isHovered(int i, int j, int k, double d, double e) {
        int l = i + this.getX(k);
        int m = j + this.getY(k);
        return d > l && d < l + this.width && e > m && e < m + this.height;
    }

    static {
        int i = 0;

        for (TabType tabType : values()) {
            i += tabType.max;
        }

        MAX = i;
    }
}


package net.minecraft.client.gui.screen.advancement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
enum AdvancementTabType {
    ABOVE(0, 0, 28, 32, 8),
    BELOW(84, 0, 28, 32, 8),
    LEFT(0, 64, 32, 28, 5),
    RIGHT(96, 64, 32, 28, 5);

    private final int field_2674;
    private final int field_2672;
    private final int field_2671;
    private final int field_2670;
    private final int field_2669;

    AdvancementTabType(int i, int j, int k, int l, int m) {
        this.field_2674 = i;
        this.field_2672 = j;
        this.field_2671 = k;
        this.field_2670 = l;
        this.field_2669 = m;
    }

    public int method_2304() {
        return this.field_2669;
    }

    public void drawBackground(DrawableHelper drawableHelper, int i, int j, boolean bl, int k) {
        int l = this.field_2674;
        if (k > 0) {
            l += this.field_2671;
        }

        if (k == this.field_2669 - 1) {
            l += this.field_2671;
        }

        int m = bl ? this.field_2672 + this.field_2670 : this.field_2672;
        drawableHelper.blit(i + this.method_2302(k), j + this.method_2305(k), l, m, this.field_2671, this.field_2670);
    }

    public void drawIcon(int i, int j, int k, ItemRenderer itemRenderer, ItemStack itemStack) {
        int l = i + this.method_2302(k);
        int m = j + this.method_2305(k);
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

    public int method_2302(int i) {
        switch (this) {
            case ABOVE:
                return (this.field_2671 + 4) * i;
            case BELOW:
                return (this.field_2671 + 4) * i;
            case LEFT:
                return -this.field_2671 + 4;
            case RIGHT:
                return 248;
            default:
                throw new UnsupportedOperationException("Don't know what this tab type is!" + this);
        }
    }

    public int method_2305(int i) {
        switch (this) {
            case ABOVE:
                return -this.field_2670 + 4;
            case BELOW:
                return 136;
            case LEFT:
                return this.field_2670 * i;
            case RIGHT:
                return this.field_2670 * i;
            default:
                throw new UnsupportedOperationException("Don't know what this tab type is!" + this);
        }
    }

    public boolean method_2303(int i, int j, int k, double d, double e) {
        int l = i + this.method_2302(k);
        int m = j + this.method_2305(k);
        return d > l && d < l + this.field_2671 && e > m && e < m + this.field_2670;
    }
}


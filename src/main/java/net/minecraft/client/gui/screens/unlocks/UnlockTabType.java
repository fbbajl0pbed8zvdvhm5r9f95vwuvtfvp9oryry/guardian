package net.minecraft.client.gui.screens.unlocks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public enum UnlockTabType {
    ABOVE(
        new UnlockTabType.Sprites(
            ResourceLocation.withDefaultNamespace("advancements/tab_above_left_selected"),
            ResourceLocation.withDefaultNamespace("advancements/tab_above_middle_selected"),
            ResourceLocation.withDefaultNamespace("advancements/tab_above_right_selected")
        ),
        new UnlockTabType.Sprites(
            ResourceLocation.withDefaultNamespace("advancements/tab_above_left"),
            ResourceLocation.withDefaultNamespace("advancements/tab_above_middle"),
            ResourceLocation.withDefaultNamespace("advancements/tab_above_right")
        ),
        28,
        32,
        8
    ),
    BELOW(
        new UnlockTabType.Sprites(
            ResourceLocation.withDefaultNamespace("advancements/tab_below_left_selected"),
            ResourceLocation.withDefaultNamespace("advancements/tab_below_middle_selected"),
            ResourceLocation.withDefaultNamespace("advancements/tab_below_right_selected")
        ),
        new UnlockTabType.Sprites(
            ResourceLocation.withDefaultNamespace("advancements/tab_below_left"),
            ResourceLocation.withDefaultNamespace("advancements/tab_below_middle"),
            ResourceLocation.withDefaultNamespace("advancements/tab_below_right")
        ),
        28,
        32,
        8
    ),
    LEFT(
        new UnlockTabType.Sprites(
            ResourceLocation.withDefaultNamespace("advancements/tab_left_top_selected"),
            ResourceLocation.withDefaultNamespace("advancements/tab_left_middle_selected"),
            ResourceLocation.withDefaultNamespace("advancements/tab_left_bottom_selected")
        ),
        new UnlockTabType.Sprites(
            ResourceLocation.withDefaultNamespace("advancements/tab_left_top"),
            ResourceLocation.withDefaultNamespace("advancements/tab_left_middle"),
            ResourceLocation.withDefaultNamespace("advancements/tab_left_bottom")
        ),
        32,
        28,
        8
    ),
    RIGHT(
        new UnlockTabType.Sprites(
            ResourceLocation.withDefaultNamespace("advancements/tab_right_top_selected"),
            ResourceLocation.withDefaultNamespace("advancements/tab_right_middle_selected"),
            ResourceLocation.withDefaultNamespace("advancements/tab_right_bottom_selected")
        ),
        new UnlockTabType.Sprites(
            ResourceLocation.withDefaultNamespace("advancements/tab_right_top"),
            ResourceLocation.withDefaultNamespace("advancements/tab_right_middle"),
            ResourceLocation.withDefaultNamespace("advancements/tab_right_bottom")
        ),
        32,
        28,
        8
    );

    private final UnlockTabType.Sprites selectedSprites;
    private final UnlockTabType.Sprites unselectedSprites;
    private final int width;
    private final int height;
    private final int max;

    UnlockTabType(final UnlockTabType.Sprites sprites, final UnlockTabType.Sprites sprites2, final int i, final int j, final int k) {
        this.selectedSprites = sprites;
        this.unselectedSprites = sprites2;
        this.width = i;
        this.height = j;
        this.max = k;
    }

    public int getMax() {
        return this.max;
    }

    public void draw(GuiGraphics guiGraphics, int i, int j, boolean bl, int k, int l, int m) {
        UnlockTabType.Sprites sprites = bl ? this.selectedSprites : this.unselectedSprites;
        ResourceLocation resourceLocation;
        if (k == 0) {
            resourceLocation = sprites.first();
        } else if (k == this.max - 1) {
            resourceLocation = sprites.last();
        } else {
            resourceLocation = sprites.middle();
        }

        guiGraphics.blitSprite(RenderType::guiTextured, resourceLocation, i + this.getX(k, l), j + this.getY(k, m), this.width, this.height);
    }

    public void drawIcon(GuiGraphics guiGraphics, int i, int j, int k, ItemStack itemStack, int l, int m) {
        int n = i + this.getX(k, l);
        int o = j + this.getY(k, m);
        switch (this) {
            case ABOVE:
                n += 6;
                o += 9;
                break;
            case BELOW:
                n += 6;
                o += 6;
                break;
            case LEFT:
                n += 10;
                o += 5;
                break;
            case RIGHT:
                n += 6;
                o += 5;
        }

        guiGraphics.renderFakeItem(itemStack, n, o);
    }

    public int getX(int i, int j) {
        switch (this) {
            case ABOVE:
                return (this.width + 4) * i;
            case BELOW:
                return (this.width + 4) * i;
            case LEFT:
                return -this.width + 4;
            case RIGHT:
                return j - 4;
            default:
                throw new UnsupportedOperationException("Don't know what this tab type is!" + this);
        }
    }

    public int getY(int i, int j) {
        switch (this) {
            case ABOVE:
                return -this.height + 4;
            case BELOW:
                return j - 4;
            case LEFT:
                return this.height * i;
            case RIGHT:
                return this.height * i;
            default:
                throw new UnsupportedOperationException("Don't know what this tab type is!" + this);
        }
    }

    public boolean isMouseOver(int i, int j, int k, double d, double e, int l, int m) {
        int n = i + this.getX(k, l);
        int o = j + this.getY(k, m);
        return d > n && d < n + this.width && e > o && e < o + this.height;
    }

    @Environment(EnvType.CLIENT)
    record Sprites(ResourceLocation first, ResourceLocation middle, ResourceLocation last) {
    }
}


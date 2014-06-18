package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ItemModelGenerator__Span {
    private final ItemModelGenerator__Facing facing;
    private int min;
    private int max;
    private final int anchor;

    public ItemModelGenerator__Span(ItemModelGenerator__Facing var1, int var2, int var3) {
        this.facing = var1;
        this.min = var2;
        this.max = var2;
        this.anchor = var3;
    }

    public void expand(int var1) {
        if (var1 < this.min) {
            this.min = var1;
        } else if (var1 > this.max) {
            this.max = var1;
        }
    }

    public ItemModelGenerator__Facing getFacing() {
        return this.facing;
    }

    public int getMin() {
        return this.min;
    }

    public int getMax() {
        return this.max;
    }

    public int getAnchor() {
        return this.anchor;
    }
}


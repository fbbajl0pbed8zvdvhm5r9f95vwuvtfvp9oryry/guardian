package net.minecraft.block;

import net.minecraft.item.Item;

public class CarrotsBlock extends CropBlock {
    public CarrotsBlock(int var1) {
        super(var1, 200);
    }

    @Override
    public int method_396(int var1, int var2) {
        if (var2 < 7) {
            if (var2 == 6) {
                var2 = 5;
            }

            return this.field_439 + (var2 >> 1);
        } else {
            return this.field_439 + 3;
        }
    }

    @Override
    protected int method_4164() {
        return Item.CARROTS.id;
    }

    @Override
    protected int method_4165() {
        return Item.CARROTS.id;
    }
}


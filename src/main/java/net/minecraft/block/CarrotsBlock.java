package net.minecraft.block;

import net.minecraft.item.Item;

public class CarrotsBlock extends WheatBlock {
    public CarrotsBlock(int var1) {
        super(var1, 200);
    }

    @Override
    public int getSprite(int var1, int var2) {
        if (var2 < 7) {
            if (var2 == 6) {
                var2 = 5;
            }

            return this.sprite + (var2 >> 1);
        } else {
            return this.sprite + 3;
        }
    }

    @Override
    protected int getSeedItem() {
        return Item.CARROT.id;
    }

    @Override
    protected int getPlantItem() {
        return Item.CARROT.id;
    }
}


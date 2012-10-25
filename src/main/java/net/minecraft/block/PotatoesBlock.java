package net.minecraft.block;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class PotatoesBlock extends CropBlock {
    public PotatoesBlock(int var1) {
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
            return this.field_439 + 4;
        }
    }

    @Override
    protected int method_4164() {
        return Item.POTATO.id;
    }

    @Override
    protected int method_4165() {
        return Item.POTATO.id;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.method_410(var1, var2, var3, var4, var5, var6, 0);
        if (!var1.isClient) {
            if (var5 >= 7 && var1.random.nextInt(50) == 0) {
                this.method_422(var1, var2, var3, var4, new ItemStack(Item.POISONOUS_POTATO));
            }
        }
    }
}


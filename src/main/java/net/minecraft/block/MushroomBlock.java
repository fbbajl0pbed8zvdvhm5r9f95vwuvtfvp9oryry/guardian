package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class MushroomBlock extends Block {
    private int variant;

    public MushroomBlock(int var1, Material var2, int var3, int var4) {
        super(var1, var3, var2);
        this.variant = var4;
    }

    @Override
    public int getSprite(int var1, int var2) {
        if (var2 == 10 && var1 > 1) {
            return this.sprite - 1;
        } else if (var2 >= 1 && var2 <= 9 && var1 == 1) {
            return this.sprite - 16 - this.variant;
        } else if (var2 >= 1 && var2 <= 3 && var1 == 2) {
            return this.sprite - 16 - this.variant;
        } else if (var2 >= 7 && var2 <= 9 && var1 == 3) {
            return this.sprite - 16 - this.variant;
        } else if ((var2 == 1 || var2 == 4 || var2 == 7) && var1 == 4) {
            return this.sprite - 16 - this.variant;
        } else if ((var2 == 3 || var2 == 6 || var2 == 9) && var1 == 5) {
            return this.sprite - 16 - this.variant;
        } else if (var2 == 14) {
            return this.sprite - 16 - this.variant;
        } else {
            return var2 == 15 ? this.sprite - 1 : this.sprite;
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        int var2 = var1.nextInt(10) - 7;
        if (var2 < 0) {
            var2 = 0;
        }

        return var2;
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Block.BROWN_MUSHROOM.id + this.variant;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Block.BROWN_MUSHROOM.id + this.variant;
    }
}


package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class LockedChestBlock extends Block {
    protected LockedChestBlock(int var1) {
        super(var1, Material.WOOD);
        this.field_439 = 26;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_439(BlockView var1, int var2, int var3, int var4, int var5) {
        if (var5 == 1) {
            return this.field_439 - 1;
        }

        if (var5 == 0) {
            return this.field_439 - 1;
        }

        int var6 = var1.getBlock(var2, var3, var4 - 1);
        int var7 = var1.getBlock(var2, var3, var4 + 1);
        int var8 = var1.getBlock(var2 - 1, var3, var4);
        int var9 = var1.getBlock(var2 + 1, var3, var4);
        byte var10 = 3;
        if (Block.field_493[var6] && !Block.field_493[var7]) {
            var10 = 3;
        }

        if (Block.field_493[var7] && !Block.field_493[var6]) {
            var10 = 2;
        }

        if (Block.field_493[var8] && !Block.field_493[var9]) {
            var10 = 5;
        }

        if (Block.field_493[var9] && !Block.field_493[var8]) {
            var10 = 4;
        }

        return var5 == var10 ? this.field_439 + 1 : this.field_439;
    }

    @Override
    public int method_395(int var1) {
        if (var1 == 1) {
            return this.field_439 - 1;
        } else if (var1 == 0) {
            return this.field_439 - 1;
        } else {
            return var1 == 3 ? this.field_439 + 1 : this.field_439;
        }
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        var1.method_3690(var2, var3, var4, 0);
    }
}

